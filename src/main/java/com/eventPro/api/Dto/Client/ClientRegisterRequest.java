package com.eventPro.api.Dto.Client;

import com.eventPro.api.Entity.Enum.Role;
import jakarta.validation.constraints.*;
import lombok.Builder;

@Builder
public record ClientRegisterRequest(
        @NotBlank @Size(max = 100)
        String name ,

        @NotBlank @Email
        String email ,

        @NotBlank @Pattern(regexp = "^(\\+\\d{1,3}|0)\\d{8,12}$", message = "Numero de téléphone invalide")
        String phone ,

        @NotBlank @Size(max = 100 , min = 6)
        String password ,

        @NotNull Role role
) {}
