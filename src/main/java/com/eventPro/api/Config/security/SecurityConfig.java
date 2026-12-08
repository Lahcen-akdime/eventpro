package com.eventPro.api.Config.security;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, CorsConfigurationSource corsConfigurationSource)throws Exception{
            http
                    .csrf(csrf->csrf.disable())
                    .sessionManagement(session->session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                    .httpBasic(basic->basic.realmName("EventPro"))


                    .authorizeHttpRequests(auth->

                            // client : get & post reservation
                            // admin : get check-in
                            // ORGANISER : post event

                            auth
                                    .requestMatchers(HttpMethod.GET,"/api/v1/events/**")
                                    .permitAll()

                                    .requestMatchers(HttpMethod.POST,"/api/v1/events").hasAnyRole(SecurityAuthorities.ORGANISER,SecurityAuthorities.ADMIN)

                                    .requestMatchers(HttpMethod.GET,"/api/v1/organizers/test").hasRole(SecurityAuthorities.ORGANISER)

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
            http.cors(cors->cors.configurationSource(corsConfigurationSource)) ;
        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource(@Value("${eventpro.cors.allowed-origins:http://localhost:4200}") List<String> origins){
        CorsConfiguration config = new CorsConfiguration() ;
        config.setAllowedOrigins(origins);
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type", "Accept"));
        config.setExposedHeaders(List.of("WWW-Authenticate"));
        config.setAllowCredentials(true);
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource() ;
        source.registerCorsConfiguration("/**",config);
        return source ;
    }

}
