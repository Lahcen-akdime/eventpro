package com.eventPro.api.Config.security.Helper;

import com.eventPro.api.Config.security.AuthenticatedUser;
import com.eventPro.api.Entity.Enum.Role;
import com.eventPro.api.Exception.UserNotLoggedInException;
import lombok.NoArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;
import java.util.UUID;

@NoArgsConstructor
public class CurrentUser {

    public static Optional<AuthenticatedUser> find() {
        Authentication a = SecurityContextHolder.getContext().getAuthentication();
        return (a != null && a.getPrincipal() instanceof AuthenticatedUser u) ? Optional.of(u) : Optional.empty();
    }

    public static AuthenticatedUser get() {
        return find().orElseThrow(() -> new UserNotLoggedInException("l'utulisateur n'est pas authentifie"));
    }

    public static UUID id(){
        return get().getId() ;
    }

    public static String email(){
        return get().getEmail() ;
    }

    public static Role role(){
        return get().getRole() ;
    }

    public static boolean isAdmin(){
        return get().getRole() == Role.ADMIN ;
    }

}
