package com.eventPro.api.Config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {


    @Bean
    public SecurityFilterChain securityConfig(HttpSecurity http){

        http.csrf(csrf->csrf.disable())
                .httpBasic(httpBasic->httpBasic.realmName("EventPro")) ;



        return http.build() ;
    }

}
