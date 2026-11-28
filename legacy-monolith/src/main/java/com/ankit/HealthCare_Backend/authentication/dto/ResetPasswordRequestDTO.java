package com.ankit.HealthCare_Backend.authentication.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "Reset password request using token from email")
public class ResetPasswordRequestDTO {

    @Schema(description = "Password reset token received in email", example = "abc123xyz...")
    @NotBlank(message = "Token cannot be blank")
    private String token;

    @Schema(description = "New password (12 to 72 characters)", example = "NewPassword@123")
    @NotBlank(message = "New password cannot be blank")
    @Size(min = 12, max = 72, message = "Password must be between 12 and 72 characters")
    private String newPassword;
}
