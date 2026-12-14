package com.healthcare.appointment.service;

import com.healthcare.appointment.dto.AppointmentDTO;
import com.healthcare.appointment.dto.AppointmentRequestDTO;
import com.healthcare.appointment.dto.AppointmentResponseDTO;
import com.healthcare.appointment.enums.AppointmentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface AppointmentService {
    AppointmentResponseDTO createAppointment(AppointmentRequestDTO requestDTO);
    AppointmentResponseDTO getAppointmentById(Long id);
    List<AppointmentResponseDTO> getAppointmentsByPatientId(Long patientId);
    List<AppointmentResponseDTO> getAppointmentsByDoctorId(Long doctorId);
    AppointmentResponseDTO updateAppointmentStatus(Long id, AppointmentStatus status);

    AppointmentDTO bookAppointmentForUser(AppointmentDTO dto, Long userId);
    List<AppointmentDTO> getPatientAppointmentsByUserId(Long userId);
    void cancelAppointment(Long id);
    Page<AppointmentDTO> getDoctorAppointmentsByUserId(Long userId, Pageable pageable);
    AppointmentDTO updateAppointmentStatusDto(Long id, AppointmentStatus status);
}
