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

    @GetMapping("/me")
    public UserDto me(){
        return userService.me() ;
    }

}
