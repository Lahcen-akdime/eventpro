package com.eventPro.api;

import com.eventPro.api.Dto.User.UserDto;
import com.eventPro.api.Entity.User;
import com.eventPro.api.Exception.AccessDeniedException;
import com.eventPro.api.Exception.InvalidCredantialsException;
import com.eventPro.api.Mapper.UserMapper;
import com.eventPro.api.Repository.UserJpaRepository;
import com.eventPro.api.Service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class) // Mockito cree les @Mock avant chaque test
@MockitoSettings(strictness = Strictness.LENIENT)
class UserServiceTest {


}