package com.eventPro.api.Config.security.jwt;

import com.eventPro.api.Config.security.AuthenticatedUser;
import com.eventPro.api.Entity.Enum.Role;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService ;

    public JwtAuthenticationFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String header = request.getHeader(HttpHeaders.AUTHORIZATION) ;
        if(header != null && header.startsWith("Bearer ")){
            try {
                Claims claims = jwtService.parse(header.substring(7)) ;
                AuthenticatedUser principal = AuthenticatedUser.fromClaims(UUID.fromString(claims.getSubject()),
                                                                    claims.get("email", String.class),
                                                                    Role.valueOf(claims.get("role",String.class)));

                SecurityContextHolder.getContext().setAuthentication(
                        new UsernamePasswordAuthenticationToken(principal,null,principal.getAuthorities())
                );
            } catch (JwtException | IllegalStateException e) {
                SecurityContextHolder.clearContext();
            } catch (IllegalArgumentException | NullPointerException e) {
                SecurityContextHolder.clearContext();
            }
        }
            filterChain.doFilter(request,response);
    }
}
