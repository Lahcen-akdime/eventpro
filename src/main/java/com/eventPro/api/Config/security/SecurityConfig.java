package com.eventPro.api.Config.security;

import com.eventPro.api.Config.security.jwt.JwtAuthenticationFilter;
import com.eventPro.api.Config.security.jwt.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@RequiredArgsConstructor
@EnableMethodSecurity
public class SecurityConfig {

    private final RestAuthenticationEntryPoint entryPoint ;
    private final RestAccessDeniedHandler deniedHandler ;
    private final String ADMIN = SecurityAuthorities.ADMIN ;
    private final String AGENT = SecurityAuthorities.AGENT ;
    private final String CLIENT = SecurityAuthorities.CLIENT ;
    private final String ORGANISATEUR = SecurityAuthorities.ORGANISATEUR ;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, CorsConfigurationSource corsConfigurationSource, JwtService jwtService)throws Exception{
        http
                .csrf(csrf->csrf.disable())
                .sessionManagement(session->session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))


                .authorizeHttpRequests(auth->

                        auth
                                .requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**").permitAll()
                                .requestMatchers(HttpMethod.GET, "/api/v1/events", "/api/v1/events/*").permitAll()
                                .requestMatchers(HttpMethod.GET, "/", "/actuator/health").permitAll()
                                .requestMatchers(HttpMethod.POST, "/api/auth/**").permitAll()
                                .requestMatchers("/error").permitAll()

                                .requestMatchers("/api/v1/admin/**").hasRole(ADMIN)
                                .requestMatchers(HttpMethod.POST, "/api/v1/clients", "/api/v1/organizers").hasRole(ADMIN)
                                .requestMatchers(HttpMethod.GET, "/api/v1/clients", "/api/v1/organizers").hasRole(ADMIN)
                                .requestMatchers(HttpMethod.GET, "/api/v1/events/*/tickets").hasAnyRole(ADMIN,AGENT)
                                .requestMatchers(HttpMethod.PATCH,
                                        "/api/v1/clients/*/activate", "/api/v1/clients/*/desactivate",
                                        "/api/v1/organizers/*/activate", "/api/v1/organizers/*/desactivate").hasRole(ADMIN)

                                .requestMatchers(HttpMethod.POST, "/api/v1/events/*/tickets/verify", "/api/v1/events/*/tickets/scan")
                                .hasAnyRole(AGENT, ADMIN)

                                .requestMatchers(HttpMethod.POST, "/api/v1/events").hasAnyRole(ORGANISATEUR, ADMIN)
                                .requestMatchers(HttpMethod.PUT, "/api/v1/events/*").hasAnyRole(ORGANISATEUR, ADMIN)
                                .requestMatchers(HttpMethod.PATCH, "/api/v1/events/*/publish", "/api/v1/events/*/cancel").hasAnyRole(ORGANISATEUR, ADMIN)
                                .requestMatchers(HttpMethod.POST, "/api/v1/organizers/promotions").hasAnyRole(ORGANISATEUR, ADMIN)
                                .requestMatchers(HttpMethod.PUT, "/api/v1/organizers/promotions/*").hasAnyRole(ORGANISATEUR, ADMIN)
                                .requestMatchers(HttpMethod.GET, "/api/v1/organizers/promotions", "/api/v1/organizers/promotions/*").authenticated()

                                .requestMatchers(HttpMethod.GET, "/api/v1/clients/reservations/search").hasRole(ADMIN)
                                .requestMatchers("/api/v1/clients/reservations/**").hasAnyRole(CLIENT, ADMIN)
                                .requestMatchers("/api/v1/clients/*/reservations/*/payments", "/api/v1/clients/*/payments/*").hasAnyRole(CLIENT, ADMIN)
                                .requestMatchers("/api/v1/clients/refunds", "/api/v1/clients/refunds/*").hasAnyRole(CLIENT, ADMIN)
                                .requestMatchers(HttpMethod.GET, "/api/v1/clients/*/tickets").hasAnyRole(CLIENT, ORGANISATEUR, AGENT, ADMIN)

                                .requestMatchers(HttpMethod.GET, "/api/v1/users/me").authenticated()
                                .requestMatchers("/api/v1/clients/**").hasRole(CLIENT)
                                .requestMatchers("/api/v1/organizers/**").hasRole(ORGANISATEUR)

                                .anyRequest().authenticated())
                .addFilterBefore(new JwtAuthenticationFilter(jwtService), UsernamePasswordAuthenticationFilter.class)

                .cors(cors->cors.configurationSource(corsConfigurationSource))
                .exceptionHandling(e -> e.authenticationEntryPoint(entryPoint).accessDeniedHandler(deniedHandler));
        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource(@Value("${eventpro.cors.allowed-origins:http://localhost:4200}") List<String> origins){
        CorsConfiguration config = new CorsConfiguration() ;
        config.setAllowedOrigins(origins);
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE","OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type", "Accept"));
        config.setExposedHeaders(List.of("WWW-Authenticate"));
        config.setAllowCredentials(false);
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource() ;
        source.registerCorsConfiguration("/**",config);
        return source ;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

}