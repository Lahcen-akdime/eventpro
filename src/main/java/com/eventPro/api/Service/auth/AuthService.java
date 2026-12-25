package com.eventPro.api.Service.auth;

import com.eventPro.api.Config.security.AuthenticatedUser;
import com.eventPro.api.Config.security.jwt.JwtProperties;
import com.eventPro.api.Config.security.jwt.JwtService;
import com.eventPro.api.Config.security.jwt.RefreshTokenService;
import com.eventPro.api.Dto.Client.ClientRegisterRequest;
import com.eventPro.api.Dto.Jwt.AuthResponse;
import com.eventPro.api.Dto.Organizer.OrganizerRegisterRequest;
import com.eventPro.api.Dto.User.RegisterRequest;
import com.eventPro.api.Dto.User.UserDto;
import com.eventPro.api.Dto.User.UserLoginRequest;
import com.eventPro.api.Entity.Enum.Role;
import com.eventPro.api.Entity.User;
import com.eventPro.api.Entity.jwt.RefreshToken;
import com.eventPro.api.Exception.EmailAlreadyExistException;
import com.eventPro.api.Exception.InvalidCredantialsException;
import com.eventPro.api.Exception.InvalidOperationException;
import com.eventPro.api.Repository.RefreshTokenRepository;
import com.eventPro.api.Repository.UserJpaRepository;
import com.eventPro.api.Service.ClientService;
import com.eventPro.api.Service.OrganizerService;
import lombok.Builder;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AccountStatusUserDetailsChecker;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserJpaRepository userJpaRepository ;
    private final PasswordEncoder passwordEncoder ;
    private final ClientService clientService ;
    private final OrganizerService organizerService ;
    private final JwtService jwtService ;
    private final RefreshTokenService refTokenService ;
    private final JwtProperties jwtProperties;
    private final AuthenticationManager authenticationManager ;

    @Transactional
    public UserDto register(RegisterRequest request){
        if (request.role() != Role.CLIENT && request.role() != Role.ORGANISATEUR){
            throw new InvalidOperationException("ce utilisateur n'est pas client ou organisateur");
        }
        if (userJpaRepository.existsByEmailIgnoreCase(request.email())){
            throw new EmailAlreadyExistException(request.email());
        }

        String hashedPassword = passwordEncoder.encode(request.password()) ;

        UserDto userDto = UserDto.builder().name(request.name()).email(request.email()).role(request.role()).build() ;

        if(request.role().equals(Role.CLIENT)){
            clientService.save(userDto,hashedPassword,request.phone()) ;
        }
        if (request.role().equals(Role.ORGANISATEUR)){
            organizerService.save(userDto,hashedPassword) ;
        }
        return userDto ;
    }

    @Transactional
    public AuthResponse login(UserLoginRequest request){
        Authentication auth =
                authenticationManager
                        .authenticate(UsernamePasswordAuthenticationToken
                        .unauthenticated(request.email(),request.password())) ;
        AuthenticatedUser principal = (AuthenticatedUser) auth.getPrincipal() ;
        return buildAccessAndRefreshToken(principal);
    }


    private AuthResponse buildAccessAndRefreshToken(AuthenticatedUser principal){
        User user = userJpaRepository.getReferenceById(principal.getId()) ;
        return new AuthResponse(jwtService.generateAccessToken(principal),
                refTokenService.create(user),"Bearer",
                                jwtProperties.accessExpirationMs()
        ) ;
    }

    @Transactional
    public void logout(String refreshToken){
        refTokenService.revoke(refreshToken);
    }

    @Transactional
    public AuthResponse refresh(String raw) {
        RefreshToken old = refTokenService.consume(raw);
        AuthenticatedUser principal = AuthenticatedUser.from(old.getUser());
        new AccountStatusUserDetailsChecker().check(principal);
        return buildAccessAndRefreshToken(principal);
    }

}
