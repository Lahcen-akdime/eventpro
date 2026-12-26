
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
import org.springframework.test.web.servlet.ResultMatcher;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath ;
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

    @Test
    void catalogue_public_sans_token() throws Exception {
        mockMvc.perform(get("/api/v1/events"))
                .andExpect(status().isOk());
    }

    @Test
    void creation_evenement_sans_token_donne_401() throws Exception {
        mockMvc.perform(post("/api/v1/events")
                        .contentType(APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void creation_evenement_par_un_client_donne_403() throws Exception {
        mockMvc.perform(post("/api/v1/events")
                        .contentType(APPLICATION_JSON)
                        .content("{}")
                        .with(tokenOf(
                                "kc-client-1",
                                "c1@eventpro.local",
                                "CLIENT"
                        )))
                .andExpect(status().isForbidden());
    }

    @Test
    void creation_evenement_par_un_organisateur_passe_la_securite() throws Exception {
        mockMvc.perform(post("/api/v1/events")
                        .contentType(APPLICATION_JSON)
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

    @Test
    void organisateur_cree_un_evenement_201() throws Exception {
        String body = """
        {"title":"Concert test","description":"Test","place":"Agadir","capacite":100,
         "startDate":"2027-02-10T20:00:00","endDate":"2027-02-10T23:00:00",
         "openDate":"2026-12-20T09:00:00","closeDate":"2027-02-09T18:00:00",
         "categories":[{"name":"Standard","unitPrice":100.00,"totalQuantity":50,"MaxPerClient":4}]}""";

        mockMvc.perform(post("/api/v1/events").contentType(APPLICATION_JSON).content(body)
                        .with(tokenOf("kc-org-1", "o1@eventpro.local", "ORGANISATEUR")))
                .andExpect(status().isCreated())
                .andExpect((ResultMatcher) jsonPath("$.state").value("DRAFT"))
                .andExpect((ResultMatcher) jsonPath("$.id").exists());
    }
}
