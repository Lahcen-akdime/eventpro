
package com.eventPro.api.security;

import com.eventPro.api.Config.security.keycloak.KeycloakJwtAuthenticationConverter;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SecurityIntegrationTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    KeycloakJwtAuthenticationConverter converter;

    private RequestPostProcessor tokenOf(String sub, String email, String... roles) {
        Instant now = Instant.now();

        Jwt jwt = Jwt.withTokenValue("test")
                .header("alg", "RS256")
                .subject(sub)
                .claim("email", email)
                .claim("name", email)
                .claim("aud", List.of("eventpro-api"))
                .claim("realm_access", Map.of("roles", List.of(roles)))
                .issuedAt(now)
                .expiresAt(now.plusSeconds(900))
                .build();

        return SecurityMockMvcRequestPostProcessors.authentication(
                converter.convert(jwt)
        );
    }

    @Test // TI-01
    void catalogue_public_sans_token() throws Exception {
        mockMvc.perform(get("/api/v1/events"))
                .andExpect(status().isOk());
    }

    @Test // TI-02
    void creation_evenement_sans_token_donne_401() throws Exception {
        mockMvc.perform(post("/api/v1/events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isUnauthorized());
    }

    @Test // TI-03
    void creation_evenement_par_un_client_donne_403() throws Exception {
        mockMvc.perform(post("/api/v1/events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}")
                        .with(tokenOf(
                                "kc-client-1",
                                "c1@eventpro.local",
                                "CLIENT"
                        )))
                .andExpect(status().isForbidden());
    }

    @Test // TI-04
    void creation_evenement_par_un_organisateur_passe_la_securite() throws Exception {
        mockMvc.perform(post("/api/v1/events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}")
                        .with(tokenOf(
                                "kc-org-1",
                                "o1@eventpro.local",
                                "ORGANISATEUR"
                        )))
                .andExpect(status().isBadRequest());
    }

    @Test
    void token_invalide_donne_401() throws Exception {
        mockMvc.perform(get("/api/v1/users/me")
                        .header("Authorization", "Bearer abc.def.ghi"))
                .andExpect(status().isUnauthorized());
    }
}
