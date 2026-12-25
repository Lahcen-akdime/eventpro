package com.eventPro.api.Service.auth;

import com.eventPro.api.Entity.*;
import com.eventPro.api.Entity.Enum.Role;
import com.eventPro.api.Repository.UserJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class KeycloakUserProvisioner {

    private final UserJpaRepository userJpaRepository;

    @Transactional
    public User findOrCreate(String keycloakId, String email, String name, Role role) {
        User existing = userJpaRepository.findByKeycloakId(keycloakId)
                .or(() -> userJpaRepository.findByEmailIgnoreCase(email))
                .orElse(null);

        if (existing != null) {
            if (existing.getKeycloakId() != null && !existing.getKeycloakId().equals(keycloakId)) {
                throw new IllegalStateException("Cet e-mail est déjà lié à un autre compte Keycloak");
            }
            if (existing.getRole() != role) {
                throw new IllegalStateException("Le rôle du token ne correspond pas au compte local");
            }
            if (existing.getKeycloakId() == null) {
                existing.setKeycloakId(keycloakId);
            }
            return existing;
        }

        User created = switch (role) {
            case CLIENT -> Client.builder().name(name).email(email).role(role).keycloakId(keycloakId).build();
            case ORGANISATEUR -> Organizer.builder().name(name).email(email).role(role).keycloakId(keycloakId).build();
            case AGENT -> ControllAgent.builder().name(name).email(email).role(role).keycloakId(keycloakId).build();
            case ADMIN -> Admin.builder().name(name).email(email).role(role).keycloakId(keycloakId).build();
        };
        return userJpaRepository.save(created);
    }
}
