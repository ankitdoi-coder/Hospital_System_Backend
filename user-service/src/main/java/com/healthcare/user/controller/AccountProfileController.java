package com.healthcare.user.controller;

import com.healthcare.user.dto.DoctorProfileDTO;
import com.healthcare.user.dto.PatientProfileDTO;
import com.healthcare.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class AccountProfileController {
    private final UserService userService;

    @GetMapping("/api/patient/profile")
    public ResponseEntity<PatientProfileDTO> getPatientProfile(
            @RequestHeader("X-User-Email") String email) {
        return ResponseEntity.ok(userService.getMyPatientProfile(email));
    }

    @PutMapping("/api/patient/profile")
    public ResponseEntity<PatientProfileDTO> updatePatientProfile(
            @RequestHeader("X-User-Email") String email,
            @RequestBody PatientProfileDTO profile) {
        return ResponseEntity.ok(userService.updateMyPatientProfile(email, profile));
    }

    @GetMapping("/api/doctor/profile")
    public ResponseEntity<DoctorProfileDTO> getDoctorProfile(
            @RequestHeader("X-User-Email") String email) {
        return ResponseEntity.ok(userService.getMyDoctorProfile(email));
    }

    @PutMapping("/api/doctor/profile")
    public ResponseEntity<DoctorProfileDTO> updateDoctorProfile(
            @RequestHeader("X-User-Email") String email,
            @RequestBody DoctorProfileDTO profile) {
        return ResponseEntity.ok(userService.updateMyDoctorProfile(email, profile));
    }

    @GetMapping("/api/patient/doctors")
    public ResponseEntity<?> listApprovedDoctors() {
        return ResponseEntity.ok(userService.getAllDoctors());
    }
}
