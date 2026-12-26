package com.eventPro.api.security;

import com.eventPro.api.Config.security.keycloak.KeycloakJwtAuthenticationConverter;
import com.eventPro.api.Entity.Client;
import com.eventPro.api.Entity.Enum.Role;
import com.eventPro.api.Service.auth.KeycloakUserProvisioner;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.InvalidBearerTokenException;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class KeycloakJwtAuthenticationConverterTest {

    @Mock
    KeycloakUserProvisioner provisioner;
    @InjectMocks
    KeycloakJwtAuthenticationConverter converter;

    private Jwt jwt(String... roles) {
        return Jwt.withTokenValue("t").header("alg", "RS256").subject("kc-123")
                .claim("email", "client.a@eventpro.local").claim("name", "Client A")
                .claim("realm_access", Map.of("roles", List.of(roles))).build();
    }

    @Test
    void transforme_le_role_en_autorite_et_ignore_les_roles_techniques() {
        Client local = Client.builder().id(UUID.randomUUID()).name("Client A")
                .email("client.a@eventpro.local").role(Role.CLIENT).build();
        when(provisioner.findOrCreate("kc-123", "client.a@eventpro.local", "Client A", Role.CLIENT)).thenReturn(local);

        AbstractAuthenticationToken auth = converter.convert(jwt("CLIENT", "offline_access", "uma_authorization"));

        assertThat(auth.getAuthorities()).extracting(GrantedAuthority::getAuthority)
                .containsExactly("ROLE_CLIENT");
    }

    @Test
    void refuse_un_token_sans_role_eventpro() {
        assertThatThrownBy(() -> converter.convert(jwt("offline_access")))
                .isInstanceOf(InvalidBearerTokenException.class);
    }
}