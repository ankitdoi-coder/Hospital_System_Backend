package com.healthcare.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ResetPasswordRequestDTO {
    @NotBlank
    private String token;

    @NotBlank
    @Size(min = 12, max = 72, message = "Password must be between 12 and 72 characters")
    private String newPassword;
}
