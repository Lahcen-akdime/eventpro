package com.eventPro.api.Config.security.keycloak;

import com.eventPro.api.Config.security.AuthenticatedUser;
import com.eventPro.api.Entity.Enum.Role;
import com.eventPro.api.Entity.User;
import com.eventPro.api.Service.auth.KeycloakUserProvisioner;
import lombok.RequiredArgsConstructor;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.InvalidBearerTokenException;
import org.springframework.stereotype.Component;

import java.lang.annotation.Annotation;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class KeycloakJwtAuthenticationConverter implements Converter<Jwt, AbstractAuthenticationToken> {

    private static final List<String> BUSINESS_ROLES = List.of("ADMIN", "ORGANISATEUR", "AGENT", "CLIENT");

    private final KeycloakUserProvisioner provisioner;

    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {
        List<String> roles = extractRoles(jwt);
        if (roles.isEmpty()) {
            throw new InvalidBearerTokenException("Aucun rôle EventPro dans le token");
        }
        String email = jwt.getClaimAsString("email");
        if (email == null) {
            throw new InvalidBearerTokenException("Claim email absent du token");
        }
        String name = Optional.ofNullable(jwt.getClaimAsString("name"))
                .orElse(jwt.getClaimAsString("preferred_username"));

        // le rôle le plus élevé décide du type de profil local
        Role mainRole = BUSINESS_ROLES.stream().filter(roles::contains).findFirst().map(Role::valueOf).orElseThrow();

        User local;
        try {
            local = provisioner.findOrCreate(jwt.getSubject(), email, name, mainRole);
        } catch (IllegalStateException e) {
            throw new InvalidBearerTokenException(e.getMessage());
        }
        if (!Boolean.TRUE.equals(local.getIsActive())) {
            throw new DisabledException("Compte désactivé");
        }

        AuthenticatedUser principal = AuthenticatedUser.fromKeycloak(local.getId(), jwt.getSubject(), email, local.getRole());
        List<GrantedAuthority> authorities = roles.stream()
                .<GrantedAuthority>map(r -> new SimpleGrantedAuthority("ROLE_" + r))
                .toList();
        return new UsernamePasswordAuthenticationToken(principal, jwt, authorities);
    }

    static List<String> extractRoles(Jwt jwt) {
        Map<String, Object> realmAccess = jwt.getClaim("realm_access");
        if (realmAccess == null || !(realmAccess.get("roles") instanceof Collection<?> raw)) {
            return List.of();
        }
        return raw.stream().map(String::valueOf).filter(BUSINESS_ROLES::contains).toList();
    }

    @Override
    public boolean autoApply() {
        return false;
    }

    @Override
    public Class<? extends Annotation> annotationType() {
        return null;
    }
}
