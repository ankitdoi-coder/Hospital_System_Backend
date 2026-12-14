package com.ankit.HealthCare_Backend.usermanagement.doctor.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.ankit.HealthCare_Backend.prescription.dto.PrescriptionDTO;
import com.ankit.HealthCare_Backend.usermanagement.doctor.dto.DoctorDTO;
import com.ankit.HealthCare_Backend.usermanagement.patient.dto.PatientDTO;

import io.swagger.v3.oas.annotations.parameters.RequestBody;

public interface DoctorService {
    Page<PatientDTO> getMyPatients(Pageable pageable, Long userId);
    PrescriptionDTO createPrescription(@RequestBody PrescriptionDTO prescriptionDTO);
    List<PrescriptionDTO> getMyPrescriptions(Long userId);
    DoctorDTO getMyProfile();
    DoctorDTO updateMyProfile(DoctorDTO doctorDTO);
}
