package com.eventPro.api.security;

import com.eventPro.api.Config.security.AuthenticatedUser;
import com.eventPro.api.Config.security.keycloak.KeycloakJwtAuthenticationConverter;
import com.eventPro.api.Entity.Event;
import com.eventPro.api.Entity.Paiment;
import com.eventPro.api.Entity.Promotion;
import com.eventPro.api.Entity.Remboursement;
import com.eventPro.api.Repository.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.Answers.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class IdorIntegrationTest {

    @Autowired MockMvc mockMvc;
    @Autowired
    KeycloakJwtAuthenticationConverter converter;

    // On remplace ces repositories par de fausses versions : on contrôle ce qu'elles renvoient
    @MockitoBean
    PaimentJpaRepository paimentJpaRepository;
    @MockitoBean
    RemboursementJpaRepository remboursementJpaRepository;
    @MockitoBean
    ReservationJpaRepository reservationJpaRepository;
    @MockitoBean
    EventJpaRepository eventJpaRepository;
    @MockitoBean
    PromotionJpaRepository promotionJpaRepository;

    // Fabrique un utilisateur connecté, comme si Keycloak avait émis son token
    private Authentication authOf(String sub, String email, String... roles) {
        Jwt jwt = Jwt.withTokenValue("test").header("alg", "RS256").subject(sub)
                .claim("email", email).claim("name", email)
                .claim("aud", List.of("eventpro-api"))
                .claim("realm_access", Map.of("roles", List.of(roles)))
                .issuedAt(Instant.now()).expiresAt(Instant.now().plusSeconds(900)).build();
        return converter.convert(jwt);
    }

    private UUID idOf(Authentication auth) {
        return ((AuthenticatedUser) auth.getPrincipal()).getId();
    }

    @Test
    void client_ne_peut_pas_lire_le_paiement_dun_autre_client() throws Exception {
        Authentication clientA = authOf("kc-client-a", "a@eventpro.local", "CLIENT");
        UUID paymentId = UUID.randomUUID();

        Paiment paiment = mock(Paiment.class, RETURNS_DEEP_STUBS);
        when(paiment.getReservation().getClient().getId()).thenReturn(UUID.randomUUID()); // un AUTRE client
        when(paimentJpaRepository.findById(paymentId)).thenReturn(Optional.of(paiment));

        mockMvc.perform(get("/api/v1/clients/{clientId}/payments/{id}", idOf(clientA), paymentId)
                        .with(authentication(clientA)))
                .andExpect(status().isForbidden());
    }

    @Test
    void client_ne_peut_pas_lire_le_remboursement_dun_autre_client() throws Exception {
        Authentication clientA = authOf("kc-client-a", "a@eventpro.local", "CLIENT");
        UUID refundId = UUID.randomUUID();

        Remboursement refund = mock(Remboursement.class, RETURNS_DEEP_STUBS);
        when(refund.getPaiment().getReservation().getClient().getId()).thenReturn(UUID.randomUUID());
        when(remboursementJpaRepository.findById(refundId)).thenReturn(Optional.of(refund));

        mockMvc.perform(get("/api/v1/clients/refunds/{id}", refundId)
                        .with(authentication(clientA)))
                .andExpect(status().isForbidden());
    }

    @Test
    void organisateur_ne_peut_pas_creer_une_promotion_sur_levenement_dun_autre() throws Exception {
        UUID eventId = UUID.randomUUID();
        Event event = mock(Event.class, RETURNS_DEEP_STUBS);
        when(event.getOrganizer().getId()).thenReturn(UUID.randomUUID());
        when(eventJpaRepository.findById(eventId)).thenReturn(Optional.of(event));

        String body = """
        {"code":"PROMO2027","typeReduction":"PERCENTAGE","valeurReduction":10,
         "startDate":"2027-01-01T00:00:00","endDate":"2027-02-01T00:00:00",
         "limiteUtilisation":100,"event_id":"%s"}""".formatted(eventId);

        mockMvc.perform(post("/api/v1/organizers/promotions").contentType(APPLICATION_JSON).content(body)
                        .with(authentication(authOf("kc-org-2", "org2@eventpro.local", "ORGANISATEUR"))))
                .andExpect(status().isForbidden());
    }

    @Test
    void organisateur_ne_peut_pas_modifier_la_promotion_dun_autre() throws Exception {
        UUID promoId = UUID.randomUUID();
        Promotion promo = mock(Promotion.class, RETURNS_DEEP_STUBS);
        when(promo.getEvent().getOrganizer().getId()).thenReturn(UUID.randomUUID());
        when(promotionJpaRepository.findById(promoId)).thenReturn(Optional.of(promo));

        String body = """
        {"valeurReduction":15,"startDate":"2027-01-01T00:00:00",
         "endDate":"2027-02-01T00:00:00","limiteUtilisation":50}""";

        mockMvc.perform(put("/api/v1/organizers/promotions/{id}", promoId)
                        .contentType(APPLICATION_JSON).content(body)
                        .with(authentication(authOf("kc-org-2", "org2@eventpro.local", "ORGANISATEUR"))))
                .andExpect(status().isForbidden());
    }
}
