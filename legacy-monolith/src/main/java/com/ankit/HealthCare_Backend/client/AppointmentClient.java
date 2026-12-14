package com.ankit.HealthCare_Backend.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@FeignClient(name = "appointment-service")
public interface AppointmentClient {

    @GetMapping("/api/appointments/{id}")
    AppointmentSummaryDTO getAppointmentById(@PathVariable("id") Long id);

    @GetMapping("/api/appointments/patient/{patientId}")
    List<AppointmentSummaryDTO> getAppointmentsByPatientId(@PathVariable("patientId") Long patientId);

    @GetMapping("/api/appointments/doctor/{doctorId}")
    List<AppointmentSummaryDTO> getAppointmentsByDoctorId(@PathVariable("doctorId") Long doctorId);
}
