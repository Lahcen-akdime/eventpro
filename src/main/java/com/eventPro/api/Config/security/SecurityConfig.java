package com.eventPro.api.Config.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    /*
    Organizer promotions

Consulter une promotion
GET/api/v1/organizers/promotions/{promotionId}

Modifier une promotion
PUT/api/v1/organizers/promotions/{promotionId}

Lister les promotions de l'organisateur
GET/api/v1/organizers/promotions

create promotion
POST/api/v1/organizers/promotions


organizers

Consulter mon profil
GET/api/v1/organizers/me

Modifier mon profil
PUT/api/v1/organizers/me

Lister les organisateurs avec pagination
GET/api/v1/organizers

Inscrire un nouvel organisateur
POST/api/v1/organizers

desactiver un organizateur
PATCH/api/v1/organizers/{id}/desactivate

Activer le organizateur
PATCH/api/v1/organizers/{id}/activate


events

view event
GET/api/v1/events/{id}

Modifier un événement en brouillon
PUT/api/v1/events/{id}

Events list
GET/api/v1/events

save event
POST/api/v1/events

Publiish event
PATCH/api/v1/events/{id}/publish

Annuler un événement
PATCH/api/v1/events/{id}/cancel

clients
consulter le profil
GET/api/v1/clients/me

Modifier mon profil
PUT/api/v1/clients/me

tous les clients
GET/api/v1/clients

Inscrire un nouveau client
POST/api/v1/clients

Activer un client
PATCH/api/v1/clients/{id}/desactivate

Activer le client
PATCH/api/v1/clients/{id}/activate

users-controller
POST/api/v1/users/login

agent-ticket-controller
POST/api/v1/events/{eventId}/tickets/verify

POST/api/v1/events/{eventId}/tickets/scan

client-paiement-controller
POST/api/v1/clients/{clientId}/reservations/{reservationId}/payments

Reservations
GET/api/v1/clients/{clientId}/payments/{paymentId}

create reservation
POST/api/v1/clients/reservations

Annuler une réservation en attente de paiement
POST/api/v1/clients/reservations/{reservationId}/cancel

Consulter une réservation
GET/api/v1/clients/reservations/{reservationId}

Lister les réservations du client avec leur email , quantite
GET/api/v1/clients/reservations/recherche?email={email}?categoryName={categoryName}?QuantiteMin={QuantiteMin}

Lister les réservations du client
GET/api/v1/clients/reservations/my

Refunds
POST/api/v1/clients/reservations/{reservationId}/refunds

GET/api/v1/clients/refunds

client-ticket-controller
GET/api/v1/clients/refunds/{refundId}

admin-controller
GET/api/v1/clients/{clientId}/tickets

admin-reservation-controller
GET/api/v1/admin

Lister tous les réservations
GET/api/v1/admin/reservations

Admin Refunds
GET/api/v1/admin/refunds

     */


    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)throws Exception{
            http
                    .csrf(csrf->csrf.disable())
                    .sessionManagement(session->session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                    .httpBasic(basic->basic.realmName("EventPro"))


                    .authorizeHttpRequests(auth->

                            auth
                                    .requestMatchers(HttpMethod.GET,"api/v1/events/**")
                                    .permitAll()
                                    .requestMatchers(HttpMethod.POST,"api/v1/events").hasAnyRole(SecurityAuthorities.ORGANISER,SecurityAuthorities.ADMIN)

                                    .requestMatchers(HttpMethod.PATCH,"/api/v1/events/*/publish").hasAnyRole(SecurityAuthorities.ORGANISER,SecurityAuthorities.ADMIN)

                                    .requestMatchers(HttpMethod.POST,"/api/v1/clients/reservations").hasRole(SecurityAuthorities.CLIENT)

                                    .requestMatchers(HttpMethod.GET,"/api/v1/clients/reservations").hasAnyRole(SecurityAuthorities.CLIENT,SecurityAuthorities.ADMIN)

                                    .requestMatchers(HttpMethod.POST,"/api/v1/clients/{clientId}/reservations/*/payments").hasRole(SecurityAuthorities.CLIENT)

                                    .requestMatchers(HttpMethod.GET,"/api/v1/clients/{clientId}/payments/**").hasAnyRole(SecurityAuthorities.CLIENT,SecurityAuthorities.ADMIN)

                                    .requestMatchers(HttpMethod.POST,"/api/v1/clients/reservations/{reservationId}/refunds").hasAnyRole(SecurityAuthorities.CLIENT,SecurityAuthorities.ADMIN)

                                    .requestMatchers(HttpMethod.GET,"/api/v1/check-in").hasRole(SecurityAuthorities.ADMIN)

                                    .requestMatchers("/api/v1/admin/**").hasRole(SecurityAuthorities.ADMIN)

                                    .requestMatchers(HttpMethod.GET, "/api/v1/users/me").authenticated()

                                    .requestMatchers("/api/v1/clients/**").hasRole(SecurityAuthorities.CLIENT)

                                    .requestMatchers("/api/v1/organizers/**").hasRole(SecurityAuthorities.ORGANISER)

                                    .anyRequest().authenticated())

                    .logout(logout->logout.permitAll()) ;
        return http.build();
    }

}
