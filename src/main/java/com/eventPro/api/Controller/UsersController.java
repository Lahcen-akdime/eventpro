package com.eventPro.api.Controller;

import com.eventPro.api.Dto.Jwt.AuthResponse;
import com.eventPro.api.Dto.Jwt.RefreshRequest;
import com.eventPro.api.Dto.User.RegisterRequest;
import com.eventPro.api.Dto.User.UserDto;
import com.eventPro.api.Dto.User.UserLoginRequest;
import com.eventPro.api.Service.UserService;
import com.eventPro.api.Service.auth.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("api/v1/users")
@RequiredArgsConstructor
public class UsersController {

    private final UserService userService ;
    private final AuthService authService ;


    @PostMapping("/login")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public UserDto login(@RequestBody @Valid UserLoginRequest request, HttpServletRequest servletRequest){
        UserDto userDto = userService.login(request.email(),request.password()) ;
        UserService.saveEmailInSession(request.email(),servletRequest);
        return userDto ;
    }

    @PostMapping("/register") @ResponseStatus(HttpStatus.CREATED)
    public UserDto register(@Valid @RequestBody RegisterRequest r) {
        return authService.register(r) ;
    }

    @PostMapping("/logout") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@Valid @RequestBody RefreshRequest r) {
        authService.logout(r.refreshToken());
    }

    @PostMapping("/refresh")
    public AuthResponse refresh(@Valid @RequestBody RefreshRequest r) {
        return authService.refresh(r.refreshToken());
    }

    @GetMapping("/me")
    public String me(){
        return "my account" ;
    }

}
