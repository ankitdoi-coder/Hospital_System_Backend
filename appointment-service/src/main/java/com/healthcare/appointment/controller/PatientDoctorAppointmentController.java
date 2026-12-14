package com.healthcare.appointment.controller;

import com.healthcare.appointment.dto.AppointmentDTO;
import com.healthcare.appointment.dto.UpdateStatusDTO;
import com.healthcare.appointment.service.AppointmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class PatientDoctorAppointmentController {

    private final AppointmentService appointmentService;

    @PostMapping("/api/patient/appointments/new")
    public ResponseEntity<AppointmentDTO> newAppointment(
            @RequestBody AppointmentDTO appointmentDTO,
            @RequestHeader("X-User-Id") Long userId) {
        return ResponseEntity.ok(appointmentService.bookAppointmentForUser(appointmentDTO, userId));
    }

    @GetMapping("/api/patient/appointments/my")
    public ResponseEntity<List<AppointmentDTO>> myPatientAppointments(
            @RequestHeader("X-User-Id") Long userId) {
        return ResponseEntity.ok(appointmentService.getPatientAppointmentsByUserId(userId));
    }

    @DeleteMapping("/api/patient/appointments/{id}/cancel")
    public ResponseEntity<String> cancelAppointment(@PathVariable Long id) {
        appointmentService.cancelAppointment(id);
        return ResponseEntity.ok("Appointment cancelled successfully");
    }

    @GetMapping("/api/doctor/appointments/my")
    public ResponseEntity<Page<AppointmentDTO>> myDoctorAppointments(
            @RequestHeader("X-User-Id") Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(appointmentService.getDoctorAppointmentsByUserId(userId, PageRequest.of(page, size)));
    }

    @PutMapping("/api/doctor/appointments/{id}/status")
    public ResponseEntity<AppointmentDTO> updateDoctorAppointmentStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateStatusDTO statusDTO) {
        return ResponseEntity.ok(appointmentService.updateAppointmentStatusDto(id, statusDTO.getStatus()));
    }
}
