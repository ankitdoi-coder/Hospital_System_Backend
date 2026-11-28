package com.ankit.HealthCare_Backend.authentication.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.HttpStatus;
import org.springframework.beans.factory.annotation.Value;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import java.io.IOException;
import lombok.RequiredArgsConstructor;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import com.ankit.HealthCare_Backend.shared.dto.MessageResponseDTO;
import com.ankit.HealthCare_Backend.authentication.service.AuthService;
import com.ankit.HealthCare_Backend.authentication.dto.*;
import com.ankit.HealthCare_Backend.authentication.security.JwtService;

@Tag(name = "Authentication", description = "Password reset, OAuth2, and session endpoints (Core Service)")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthenticationController {
    private final AuthService authService;
    private final JwtService jwtService;

    @Value("${app.frontend.url:http://localhost:5173}")
    private String frontendUrl;

    // NOTE: /send-otp, /verify-otp, /register, and /login are migrated to dedicated user-service.

    @Operation(summary = "Forgot password", description = "Sends a password reset link to the registered email")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Generic response to protect account privacy")
    })
    @PostMapping("/forgot-password")
    public ResponseEntity<MessageResponseDTO> forgotPassword(@Valid @RequestBody ForgotPasswordRequestDTO request) {
        String message = authService.forgotPassword(request.getEmail());
        return ResponseEntity.ok(new MessageResponseDTO(message));
    }

    @Operation(summary = "Reset password", description = "Resets the password using the token received in the reset email")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Password reset successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid or expired reset token")
    })
    @PostMapping("/reset-password")
    public ResponseEntity<MessageResponseDTO> resetPassword(@Valid @RequestBody ResetPasswordRequestDTO request) {
        String message = authService.resetPassword(request.getToken(), request.getNewPassword());
        return ResponseEntity.ok(new MessageResponseDTO(message));
    }

    @Operation(summary = "Verify reset token", description = "Checks if the password reset token is still valid before showing the reset form")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Returns true if token is valid, false if expired")
    })
    @PostMapping("/verify-reset-token")
    public ResponseEntity<Boolean> verifyResetToken(@Valid @RequestBody VerifyResetTokenRequestDTO request) {
        boolean isValid = authService.verifyResetToken(request.getEmail(), request.getToken());
        return ResponseEntity.ok(isValid);
    }

    @Operation(summary = "OAuth2 callback", description = "Redirects to frontend with JWT token after successful Google login")
    @ApiResponse(responseCode = "302", description = "Redirects to frontend login page with token")
    @GetMapping("/oauth2/callback")
    public void oauthCallback(@RequestParam String token, HttpServletResponse response) throws IOException {
        response.sendRedirect(frontendUrl + "/login?token=" + java.net.URLEncoder.encode(token, java.nio.charset.StandardCharsets.UTF_8));
    }

    @Operation(summary = "OAuth2 error", description = "Redirects to frontend with error message if Google login fails")
    @ApiResponse(responseCode = "302", description = "Redirects to frontend login page with error")
    @GetMapping("/oauth2/error")
    public void oauthError(HttpServletResponse response) throws IOException {
        response.sendRedirect(frontendUrl + "/login?error=OAUTH_FAILED");
    }

    @Operation(summary = " JWT logout via blacklist")
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@RequestHeader("Authorization") String authHeader) {
        String token = authHeader.replace("Bearer ", "");
        jwtService.blacklistToken(token);
        return ResponseEntity.ok().build();
    }
}
