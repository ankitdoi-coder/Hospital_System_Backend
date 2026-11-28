package com.ankit.HealthCare_Backend.usermanagement.patient.service;

import java.util.List;

import com.ankit.HealthCare_Backend.appointment.dto.AppointmentDTO;
import com.ankit.HealthCare_Backend.prescription.dto.PrescriptionDTO;
import com.ankit.HealthCare_Backend.usermanagement.doctor.dto.DoctorDTO;
import com.ankit.HealthCare_Backend.usermanagement.patient.dto.PatientDTO;



public interface PatientService {
    List<DoctorDTO> getAllDoctors();
    AppointmentDTO newAppointment(AppointmentDTO appointmentDTO, Long patientUserId, String patientEmail);
    List<AppointmentDTO> getMyAppointments(Long userId);
    List<PrescriptionDTO> getMyPrescriptions(Long userId);
    PatientDTO getMyProfile();
    void makePayment(Long appointmentId);
    void cancelAppointment(Long appointmentId);
    PatientDTO updateProfile(PatientDTO patientDTO, String email);
}
