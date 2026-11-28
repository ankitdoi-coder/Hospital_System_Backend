package com.healthcare.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class VerifyResetTokenRequestDTO {
    @NotBlank
    @Email
    private String email;

    @NotBlank
    private String token;
}
