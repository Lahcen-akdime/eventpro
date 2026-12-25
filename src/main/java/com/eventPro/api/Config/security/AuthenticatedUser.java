package com.eventPro.api.Config.security;

import com.eventPro.api.Entity.Enum.Role;
import com.eventPro.api.Entity.User;
import lombok.Getter;
import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

@Getter
public class AuthenticatedUser implements UserDetails {

    private final UUID id ;
    private final String email ;
    private final Role role ;
    private final String password ;
    private final boolean enabled ;
    private String keycloakId ;   // sub du JWT Keycloak

    public static AuthenticatedUser fromKeycloak(UUID localId, String keycloakId, String email, Role role) {
        AuthenticatedUser u = new AuthenticatedUser(localId, email, null, role, true);
        u.keycloakId = keycloakId;
        return u;
    }

    private AuthenticatedUser(UUID id , String email , String password , Role role , boolean enabled){
        this.id = id ;
        this.email = email ;
        this.role = role ;
        this.password = password ;
        this.enabled = enabled ;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_"+role.name()));
    }

    public static AuthenticatedUser from(User u){
        return new AuthenticatedUser(u.getId(),u.getEmail(), u.getPassword(), u.getRole(),Boolean.TRUE.equals(u.getIsActive()));
    }

    public static AuthenticatedUser fromClaims(UUID id, String email, Role role) {
        return new AuthenticatedUser(id, email, null, role, true);
    }

    @Override
    public @Nullable String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return this.email ;
    }

    @Override
    public boolean isAccountNonExpired() {
        return UserDetails.super.isAccountNonExpired();
    }

    @Override
    public boolean isAccountNonLocked() {
        return UserDetails.super.isAccountNonLocked();
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return UserDetails.super.isCredentialsNonExpired();
    }

    @Override
    public boolean isEnabled() {
        return enabled ;
    }
}
