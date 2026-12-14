package com.healthcare.user.service;

import com.healthcare.user.dto.DoctorResponseDTO;
import com.healthcare.user.dto.PatientResponseDTO;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.healthcare.user.dto.PatientProfileDTO;
import com.healthcare.user.dto.DoctorProfileDTO;

public interface UserService {
    PatientResponseDTO getPatientById(Long id);
    DoctorResponseDTO getDoctorById(Long id);
    PatientResponseDTO getPatientByUserId(Long userId);
    DoctorResponseDTO getDoctorByUserId(Long userId);
    List<DoctorResponseDTO> getAllDoctors();
    List<PatientResponseDTO> getAllPatients();
    PatientProfileDTO getMyPatientProfile(String email);
    PatientProfileDTO updateMyPatientProfile(String email, PatientProfileDTO profile);
    DoctorProfileDTO getMyDoctorProfile(String email);
    DoctorProfileDTO updateMyDoctorProfile(String email, DoctorProfileDTO profile);
    Page<DoctorResponseDTO> getAdminDoctors(Pageable pageable);
    Page<PatientResponseDTO> getAdminPatients(Pageable pageable);
    DoctorResponseDTO setDoctorApproval(Long id, boolean approved);
}
