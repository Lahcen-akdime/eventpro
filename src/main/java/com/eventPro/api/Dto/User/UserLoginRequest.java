package com.eventPro.api.Dto.User;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;

@Builder
public record UserLoginRequest(
        @NotNull
        @Email
        String email ,

        @NotBlank
        @Size(min = 6)
        String password
){}
