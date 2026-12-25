package com.eventPro.api.Service;

import com.eventPro.api.Config.security.Helper.CurrentUser;
import com.eventPro.api.Dto.Event.EventCreateRequest;
import com.eventPro.api.Dto.Event.EventResponse;
import com.eventPro.api.Dto.Event.EventUpdateRequest;
import com.eventPro.api.Dto.Ticket.TicketResponse;
import com.eventPro.api.Dto.TicketCategory.TicketCategoryCreateRequest;
import com.eventPro.api.Dto.TicketCategory.TicketCategoryResponse;
import com.eventPro.api.Entity.Enum.Role;
import com.eventPro.api.Entity.Enum.StatutEvenement;
import com.eventPro.api.Entity.Event;
import com.eventPro.api.Entity.Organizer;
import com.eventPro.api.Entity.Reservation.Reservation;
import com.eventPro.api.Entity.Ticket;
import com.eventPro.api.Entity.TicketCategory;
import com.eventPro.api.Exception.*;
import com.eventPro.api.Mapper.EventMapper;
import com.eventPro.api.Mapper.TicketCategoryMapper;
import com.eventPro.api.Repository.EventJpaRepository;
import com.eventPro.api.Repository.OrganizerJpaRepository;

import com.eventPro.api.Repository.TicketCategoryRepository;
import com.eventPro.api.Utils.DateUtils;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EventService {

    private final EventJpaRepository eventJpaRepository;
    private final OrganizerJpaRepository organizerJpaRepository;
    private final TicketCategoryService ticketCategoryService ;
    private final TicketCategoryRepository ticketCategoryRepository ;
    private final TicketService ticketService ;
    private final EventMapper eventMapper;


    @Transactional
    @PreAuthorize("hasAnyRole('ADMIN','ORGANISATEUR')")
    public EventResponse create(EventCreateRequest request,String email) {
        DateUtils.validateDates(request.startDate(), request.endDate());
        DateUtils.validateDates(request.openDate(), request.closeDate());

        Organizer organizer  = CurrentUser.isAdmin()
                ? organizerJpaRepository.findById(
                        Optional.ofNullable(request.organizerId())
                                .orElseThrow(() -> new InvalidVDataException("organizerId obligatoire pour un ADMIN")))
                .orElseThrow(() -> new ResourceNotFoundException("Organisateur introuvable"))
                : organizerJpaRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new EmailNotFoundException("organizer introuvable"));

        Event event = eventMapper.toEntity(request);
        event.setOrganizer(organizer);
        event.setState(StatutEvenement.DRAFT);
        List<TicketCategory> tickets = new ArrayList<>() ;
        for(TicketCategoryCreateRequest ticketCreate : request.categories()){
            TicketCategory ticket = ticketCategoryService.create(event ,ticketCreate) ;
            tickets.add(ticket) ;
        }
        event.setTickets(tickets);
        Event savededEvent = eventJpaRepository.save(event);
        ticketCategoryRepository.saveAll(tickets) ;
        return eventMapper.toResponse(savededEvent) ;
    }

    @Transactional(readOnly = true)
    public EventResponse getById(UUID id) {
        Event e = findEvent(id);
        if (e.getState() != StatutEvenement.PUBLISHED) {
            boolean allowed = CurrentUser.find()
                    .map(u -> u.getRole() == Role.ADMIN || e.getOrganizer().getId().equals(u.getId()))
                    .orElse(false);
            if (!allowed) throw new EventNotFoundException("Evenement introuvable");
        }
        return eventMapper.toResponse(e);
    }

    private void isOwnerOrAdmin(Event e) {
        if (CurrentUser.isAdmin()) return;
        if (!e.getOrganizer().getId().equals(CurrentUser.id())) {
            throw new AccessDeniedException("Vous n'etes pas proprietaire de cet evenement");
        }
    }

    @Transactional(readOnly = true)
    public Page<EventResponse> getAll(Pageable pageable) {
        return eventJpaRepository.findAllByState(StatutEvenement.PUBLISHED, pageable).map(eventMapper::toResponse);
    }

    @PreAuthorize("hasAnyRole('ADMIN','ORGANISATEUR')")
    @Transactional
    public EventResponse update(UUID id, EventUpdateRequest request) {
        Event event = findEvent(id);
        isOwnerOrAdmin(event);
        if (event.getState() != StatutEvenement.DRAFT) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Seul un draft peut etre publie");
        }
        DateUtils.validateDates(event.getStartDate(), event.getEndDate());
        DateUtils.validateDates(event.getOpenDate(), event.getCloseDate());
        eventMapper.updateEntity(request, event);
        return eventMapper.toResponse(
                eventJpaRepository.save(event)
        );
    }

    @PreAuthorize("hasAnyRole('ADMIN','ORGANISATEUR')")
    @Transactional
    public EventResponse publish(UUID id) {
        Event event = findEvent(id);
        isOwnerOrAdmin(event);
        if (event.getState() != StatutEvenement.DRAFT) {
            throw new InvalidVDataException("event is not draft");
        }
        event.publier();
        return eventMapper.toResponse(eventJpaRepository.save(event));
    }

    @PreAuthorize("hasAnyRole('ADMIN','ORGANISATEUR')")
    @Transactional
    public EventResponse cancel(UUID id) {
        Event event = findEvent(id);
        isOwnerOrAdmin(event);
        if (event.getState().equals(StatutEvenement.CANCELLED)) {
            throw new InvalidVDataException("event already canceled");
        }
        event.annuler();
        return eventMapper.toResponse(eventJpaRepository.save(event));
    }

    @PreAuthorize(("hasAnyRole('ADMIN','AGENT')"))
    public List<TicketResponse> getEventTickets(UUID eventId){
        return ticketService.getEventTickets(findEvent(eventId)) ;
    }



    public Event findEvent(UUID id) {
        return eventJpaRepository.findById(id).orElseThrow(() -> new EventNotFoundException("Evenement introuvable"));
    }




}