package com.eventPro.api.security;

import com.eventPro.api.Config.security.keycloak.AudienceValidator;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class AudienceValidatorTest {

    private final AudienceValidator validator = new AudienceValidator("eventpro-api");

    private Jwt jwtWithAudience(String... aud) {
        return Jwt.withTokenValue("t").header("alg", "RS256")
                .subject("u1").claim("aud", List.of(aud)).build();
    }

    @Test
    void accepte_un_token_destine_a_eventpro_api() {
        assertThat(validator.validate(jwtWithAudience("eventpro-api", "account")).hasErrors()).isFalse();
    }

    @Test
    void refuse_un_token_destine_a_un_autre_service() {
        assertThat(validator.validate(jwtWithAudience("account")).hasErrors()).isTrue();
    }

    @Test
    void refuse_un_token_sans_audience() {
        Jwt sansAudience = Jwt.withTokenValue("t").header("alg", "RS256").subject("u1").build();
        assertThat(validator.validate(sansAudience).hasErrors()).isTrue();
    }
}