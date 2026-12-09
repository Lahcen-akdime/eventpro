package com.eventPro.api.Config.security.Helper;

import com.eventPro.api.Config.security.AuthenticatedUser;
import com.eventPro.api.Entity.Enum.Role;
import com.eventPro.api.Exception.UserNotLoggedInException;
import lombok.NoArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.UUID;

@NoArgsConstructor
public class CurrentUser {

    public static AuthenticatedUser get() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof AuthenticatedUser a) return a;
        throw new UserNotLoggedInException("l'utulisateur n'est pas authentifie");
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
