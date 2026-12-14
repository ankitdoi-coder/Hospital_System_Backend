package com.healthcare.user.service;

import com.healthcare.user.dto.DoctorResponseDTO;
import com.healthcare.user.dto.PatientResponseDTO;
import com.healthcare.user.dto.PatientProfileDTO;
import com.healthcare.user.dto.DoctorProfileDTO;
import com.healthcare.user.entity.Doctor;
import com.healthcare.user.entity.Patient;
import com.healthcare.user.repository.DoctorRepository;
import com.healthcare.user.repository.PatientRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final com.healthcare.user.repository.UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public PatientProfileDTO getMyPatientProfile(String email) {
        var user = userRepository.findByEmail(email.toLowerCase().trim())
                .orElseThrow(() -> new IllegalArgumentException("Patient account not found"));
        var patient = patientRepository.findByUserId(user.getId())
                .orElseThrow(() -> new IllegalArgumentException("Patient profile not found"));
        return toPatientProfile(patient);
    }

    @Override
    @Transactional
    public PatientProfileDTO updateMyPatientProfile(String email, PatientProfileDTO profile) {
        var user = userRepository.findByEmail(email.toLowerCase().trim())
                .orElseThrow(() -> new IllegalArgumentException("Patient account not found"));
        var patient = patientRepository.findByUserId(user.getId())
                .orElseThrow(() -> new IllegalArgumentException("Patient profile not found"));
        if (profile.getFirstName() != null) patient.setFirstName(profile.getFirstName());
        if (profile.getLastName() != null) patient.setLastName(profile.getLastName());
        if (profile.getDob() != null) patient.setDateOfBirth(profile.getDob());
        if (profile.getGender() != null) patient.setGender(profile.getGender());
        if (profile.getBloodGroup() != null) patient.setBloodGroup(profile.getBloodGroup());
        if (profile.getAddress() != null) patient.setAddress(profile.getAddress());
        if (profile.getProfilePicture() != null) patient.setProfilePicture(profile.getProfilePicture());
        if (profile.getContactNumber() != null) user.setPhone(profile.getContactNumber());
        updateFullName(user, profile.getFirstName(), profile.getLastName());
        userRepository.save(user);
        return toPatientProfile(patientRepository.save(patient));
    }

    @Override
    @Transactional(readOnly = true)
    public DoctorProfileDTO getMyDoctorProfile(String email) {
        var user = userRepository.findByEmail(email.toLowerCase().trim())
                .orElseThrow(() -> new IllegalArgumentException("Doctor account not found"));
        var doctor = doctorRepository.findByUserId(user.getId())
                .orElseThrow(() -> new IllegalArgumentException("Doctor profile not found"));
        return toDoctorProfile(doctor);
    }

    @Override
    @Transactional
    public DoctorProfileDTO updateMyDoctorProfile(String email, DoctorProfileDTO profile) {
        var user = userRepository.findByEmail(email.toLowerCase().trim())
                .orElseThrow(() -> new IllegalArgumentException("Doctor account not found"));
        var doctor = doctorRepository.findByUserId(user.getId())
                .orElseThrow(() -> new IllegalArgumentException("Doctor profile not found"));
        if (profile.getFirstName() != null) doctor.setFirstName(profile.getFirstName());
        if (profile.getLastName() != null) doctor.setLastName(profile.getLastName());
        if (profile.getSpecialty() != null) doctor.setSpecialization(profile.getSpecialty());
        if (profile.getDepartment() != null) doctor.setDepartment(profile.getDepartment());
        if (profile.getQualification() != null) doctor.setQualification(profile.getQualification());
        if (profile.getExperience() != null && !profile.getExperience().isBlank()) {
            doctor.setExperienceYears(Integer.valueOf(profile.getExperience()));
        }
        if (profile.getConsultationFee() != null) doctor.setConsultationFee(profile.getConsultationFee());
        if (profile.getProfilePicture() != null) doctor.setProfilePicture(profile.getProfilePicture());
        if (profile.getAddress() != null) doctor.setAddress(profile.getAddress());
        if (profile.getPhone() != null) user.setPhone(profile.getPhone());
        if (profile.getDob() != null) doctor.setDateOfBirth(profile.getDob());
        updateFullName(user, profile.getFirstName(), profile.getLastName());
        userRepository.save(user);
        return toDoctorProfile(doctorRepository.save(doctor));
    }

    private PatientProfileDTO toPatientProfile(Patient patient) {
        var dto = new PatientProfileDTO();
        dto.setId(patient.getId());
        dto.setUserId(patient.getUser().getId());
        dto.setFirstName(nonBlank(patient.getFirstName(), firstName(patient.getUser().getFullName())));
        dto.setLastName(nonBlank(patient.getLastName(), lastName(patient.getUser().getFullName())));
        dto.setContactNumber(patient.getUser().getPhone());
        dto.setDob(patient.getDateOfBirth());
        dto.setEmail(patient.getUser().getEmail());
        dto.setProfilePicture(patient.getProfilePicture());
        dto.setAddress(patient.getAddress());
        dto.setGender(patient.getGender());
        dto.setBloodGroup(patient.getBloodGroup());
        return dto;
    }

    private DoctorProfileDTO toDoctorProfile(Doctor doctor) {
        var dto = new DoctorProfileDTO();
        dto.setId(doctor.getId());
        dto.setUserId(doctor.getUser().getId());
        dto.setFirstName(nonBlank(doctor.getFirstName(), firstName(doctor.getUser().getFullName())));
        dto.setLastName(nonBlank(doctor.getLastName(), lastName(doctor.getUser().getFullName())));
        dto.setSpecialty(doctor.getSpecialization());
        dto.setEmail(doctor.getUser().getEmail());
        dto.setExperience(doctor.getExperienceYears() == null ? null : doctor.getExperienceYears().toString());
        dto.setApproved(doctor.isApproved());
        dto.setProfilePicture(doctor.getProfilePicture());
        dto.setAddress(doctor.getAddress());
        dto.setPhone(doctor.getUser().getPhone());
        dto.setContactNumber(doctor.getUser().getPhone());
        dto.setDob(doctor.getDateOfBirth());
        dto.setDepartment(doctor.getDepartment());
        dto.setQualification(doctor.getQualification());
        dto.setConsultationFee(doctor.getConsultationFee());
        return dto;
    }

    private void updateFullName(com.healthcare.user.entity.User user, String firstName, String lastName) {
        if (firstName != null || lastName != null) {
            String first = firstName != null ? firstName.trim() : firstName(user.getFullName());
            String last = lastName != null ? lastName.trim() : lastName(user.getFullName());
            user.setFullName((first + " " + last).trim());
        }
    }

    private String nonBlank(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value;
    }

    private String firstName(String fullName) {
        String[] names = fullName == null ? new String[0] : fullName.trim().split("\\s+", 2);
        return names.length == 0 ? "" : names[0];
    }

    private String lastName(String fullName) {
        String[] names = fullName == null ? new String[0] : fullName.trim().split("\\s+", 2);
        return names.length < 2 ? "" : names[1];
    }

    @Override
    @Transactional(readOnly = true)
    public PatientResponseDTO getPatientById(Long id) {
        log.info("Fetching patient with ID: {}", id);
        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Patient not found with ID: " + id));

        return PatientResponseDTO.builder()
                .id(patient.getId())
                .userId(patient.getUser().getId())
                .fullName(patient.getUser().getFullName())
                .firstName(nonBlank(patient.getFirstName(), firstName(patient.getUser().getFullName())))
                .lastName(nonBlank(patient.getLastName(), lastName(patient.getUser().getFullName())))
                .email(patient.getUser().getEmail())
                .phone(patient.getUser().getPhone())
                .contactNumber(patient.getUser().getPhone())
                .dob(patient.getDateOfBirth())
                .bloodGroup(patient.getBloodGroup())
                .gender(patient.getGender())
                .address(patient.getAddress())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public PatientResponseDTO getPatientByUserId(Long userId) {
        Patient patient = patientRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Patient not found for userId: " + userId));
        return PatientResponseDTO.builder()
                .id(patient.getId())
                .userId(patient.getUser().getId())
                .fullName(patient.getUser().getFullName())
                .firstName(nonBlank(patient.getFirstName(), firstName(patient.getUser().getFullName())))
                .lastName(nonBlank(patient.getLastName(), lastName(patient.getUser().getFullName())))
                .email(patient.getUser().getEmail())
                .phone(patient.getUser().getPhone())
                .contactNumber(patient.getUser().getPhone())
                .dob(patient.getDateOfBirth())
                .bloodGroup(patient.getBloodGroup())
                .gender(patient.getGender())
                .address(patient.getAddress())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public DoctorResponseDTO getDoctorByUserId(Long userId) {
        Doctor doctor = doctorRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Doctor not found for userId: " + userId));
        return toDoctorResponse(doctor);
    }

    @Override
    @Transactional(readOnly = true)
    public DoctorResponseDTO getDoctorById(Long id) {
        log.info("Fetching doctor with ID: {}", id);
        Doctor doctor = doctorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Doctor not found with ID: " + id));
        return toDoctorResponse(doctor);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DoctorResponseDTO> getAllDoctors() {
        return doctorRepository.findByIsApprovedTrue().stream()
                .map(doc -> DoctorResponseDTO.builder()
                        .id(doc.getId())
                        .userId(doc.getUser().getId())
                        .fullName(doc.getUser().getFullName())
                        .firstName(nonBlank(doc.getFirstName(), firstName(doc.getUser().getFullName())))
                        .lastName(nonBlank(doc.getLastName(), lastName(doc.getUser().getFullName())))
                        .email(doc.getUser().getEmail())
                        .specialization(doc.getSpecialization())
                        .specialty(doc.getSpecialization())
                        .department(doc.getDepartment())
                        .qualification(doc.getQualification())
                        .experienceYears(doc.getExperienceYears())
                        .experience(doc.getExperienceYears() == null ? null : doc.getExperienceYears().toString())
                        .consultationFee(doc.getConsultationFee())
                        .isApproved(doc.isApproved())
                        .profilePicture(doc.getProfilePicture())
                        .build())
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PatientResponseDTO> getAllPatients() {
        return patientRepository.findAll().stream()
                .map(p -> PatientResponseDTO.builder()
                        .id(p.getId())
                        .userId(p.getUser().getId())
                        .fullName(p.getUser().getFullName())
                        .firstName(nonBlank(p.getFirstName(), firstName(p.getUser().getFullName())))
                        .lastName(nonBlank(p.getLastName(), lastName(p.getUser().getFullName())))
                        .email(p.getUser().getEmail())
                        .phone(p.getUser().getPhone())
                        .contactNumber(p.getUser().getPhone())
                        .dob(p.getDateOfBirth())
                        .bloodGroup(p.getBloodGroup())
                        .gender(p.getGender())
                        .address(p.getAddress())
                        .build())
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<DoctorResponseDTO> getAdminDoctors(Pageable pageable) {
        return doctorRepository.findAll(pageable).map(this::toDoctorResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PatientResponseDTO> getAdminPatients(Pageable pageable) {
        return patientRepository.findAll(pageable).map(this::toPatientResponse);
    }

    @Override
    @Transactional
    public DoctorResponseDTO setDoctorApproval(Long id, boolean approved) {
        Doctor doctor = doctorRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Doctor not found with id: " + id));
        doctor.setApproved(approved);
        return toDoctorResponse(doctorRepository.save(doctor));
    }

    private DoctorResponseDTO toDoctorResponse(Doctor doctor) {
        return DoctorResponseDTO.builder()
                .id(doctor.getId()).userId(doctor.getUser().getId())
                .fullName(doctor.getUser().getFullName())
                .firstName(nonBlank(doctor.getFirstName(), firstName(doctor.getUser().getFullName())))
                .lastName(nonBlank(doctor.getLastName(), lastName(doctor.getUser().getFullName())))
                .email(doctor.getUser().getEmail()).specialization(doctor.getSpecialization())
                .specialty(doctor.getSpecialization()).department(doctor.getDepartment())
                .qualification(doctor.getQualification()).experienceYears(doctor.getExperienceYears())
                .experience(doctor.getExperienceYears() == null ? null : doctor.getExperienceYears().toString())
                .consultationFee(doctor.getConsultationFee()).isApproved(doctor.isApproved())
                .profilePicture(doctor.getProfilePicture()).build();
    }

    private PatientResponseDTO toPatientResponse(Patient patient) {
        return PatientResponseDTO.builder()
                .id(patient.getId()).userId(patient.getUser().getId())
                .fullName(patient.getUser().getFullName())
                .firstName(nonBlank(patient.getFirstName(), firstName(patient.getUser().getFullName())))
                .lastName(nonBlank(patient.getLastName(), lastName(patient.getUser().getFullName())))
                .email(patient.getUser().getEmail()).phone(patient.getUser().getPhone())
                .contactNumber(patient.getUser().getPhone()).dob(patient.getDateOfBirth())
                .bloodGroup(patient.getBloodGroup()).gender(patient.getGender()).address(patient.getAddress())
                .build();
    }
}
