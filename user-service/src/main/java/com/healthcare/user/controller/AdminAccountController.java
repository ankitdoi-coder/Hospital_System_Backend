package com.healthcare.user.controller;

import com.healthcare.user.dto.DoctorResponseDTO;
import com.healthcare.user.dto.PatientResponseDTO;
import com.healthcare.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminAccountController {
    private final UserService userService;

    @GetMapping("/doctors")
    public ResponseEntity<Page<DoctorResponseDTO>> getDoctors(
            @RequestHeader("X-User-Role") String role,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        requireAdmin(role);
        return ResponseEntity.ok(userService.getAdminDoctors(pageable(page, size)));
    }

    @GetMapping("/patients")
    public ResponseEntity<Page<PatientResponseDTO>> getPatients(
            @RequestHeader("X-User-Role") String role,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        requireAdmin(role);
        return ResponseEntity.ok(userService.getAdminPatients(pageable(page, size)));
    }

    @PutMapping("/doctors/{id}/approve")
    public ResponseEntity<DoctorResponseDTO> approveDoctor(
            @RequestHeader("X-User-Role") String role, @PathVariable Long id) {
        requireAdmin(role);
        return ResponseEntity.ok(userService.setDoctorApproval(id, true));
    }

    @PutMapping("/doctors/{id}/reject")
    public ResponseEntity<DoctorResponseDTO> rejectDoctor(
            @RequestHeader("X-User-Role") String role, @PathVariable Long id) {
        requireAdmin(role);
        return ResponseEntity.ok(userService.setDoctorApproval(id, false));
    }

    private Pageable pageable(int page, int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Page must be non-negative and size must be between 1 and 100");
        }
        return PageRequest.of(page, size);
    }

    private void requireAdmin(String role) {
        if (!"ROLE_ADMIN".equals(role)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Admin access required");
        }
    }
}
