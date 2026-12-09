package com.eventPro.api.Config.security;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@Configuration
@Profile("test-users")
public class InMemoryUsersConfig {

    @Bean
    public InMemoryUserDetailsManager userDetailsService(PasswordEncoder passwordEncoder){
        List<UserDetails> users = List.of(
                createUser("admin","Admin@123",SecurityAuthorities.ADMIN,passwordEncoder),
                createUser("organisateur","Orga@123",SecurityAuthorities.ORGANISER,passwordEncoder),
                createUser("client", "Client@123", SecurityAuthorities.CLIENT,passwordEncoder),
                createUser("agent", "Agent@123", SecurityAuthorities.CLIENT,passwordEncoder)
        );
        return new InMemoryUserDetailsManager(users) ;
    }

    private UserDetails createUser(String username,String password,String role,PasswordEncoder passwordEncoder){
        return User.withUsername(username)
                .password(passwordEncoder.encode(password))
                .roles(role)
                .build() ;
    }

}
