package com.healthcare.user.service;

import com.healthcare.user.dto.AuthResponseDTO;
import com.healthcare.user.dto.LoginRequestDTO;
import com.healthcare.user.dto.RegisterRequestDTO;
import com.healthcare.user.entity.PasswordResetToken;
import com.healthcare.user.entity.Doctor;
import com.healthcare.user.entity.Patient;
import com.healthcare.user.entity.User;
import com.healthcare.user.enums.Role;
import com.healthcare.user.repository.DoctorRepository;
import com.healthcare.user.repository.PatientRepository;
import com.healthcare.user.repository.PasswordResetTokenRepository;
import com.healthcare.user.repository.UserRepository;
import com.healthcare.user.security.JwtService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final JavaMailSender mailSender;

    @Value("${app.password-reset.mode:log}")
    private String passwordResetMode;

    @Override
    @Transactional
    public String forgotPassword(String email) {
        String normalizedEmail = email.toLowerCase().trim();
        String genericResponse = "If an account exists for that email, password reset instructions will be sent.";
        User user = userRepository.findByEmail(normalizedEmail).orElse(null);
        if (user == null || !user.isEnabled()) {
            return genericResponse;
        }

        passwordResetTokenRepository.deleteByUserId(user.getId());
        PasswordResetToken resetToken = new PasswordResetToken(UUID.randomUUID().toString(), user.getId());
        passwordResetTokenRepository.save(resetToken);

        if ("log".equalsIgnoreCase(passwordResetMode)) {
            log.warn("DEV ONLY: password reset token for userId {} is {} (expires in 10 minutes)",
                    user.getId(), resetToken.getToken());
            return genericResponse;
        }

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(user.getEmail());
        message.setSubject("Password reset instructions");
        message.setText("Your password reset token is: " + resetToken.getToken()
                + "\n\nThis token expires in 10 minutes.");
        try {
            mailSender.send(message);
        } catch (Exception ex) {
            passwordResetTokenRepository.delete(resetToken);
            log.error("Failed to send password reset email", ex);
        }
        return genericResponse;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean verifyResetToken(String email, String token) {
        User user = userRepository.findByEmail(email.toLowerCase().trim()).orElse(null);
        if (user == null) return false;
        return passwordResetTokenRepository.findByToken(token)
                .filter(reset -> reset.getUserId().equals(user.getId()))
                .filter(reset -> !reset.isUsed())
                .filter(reset -> !reset.getExpiryDate().isBefore(LocalDateTime.now()))
                .isPresent();
    }

    @Override
    @Transactional
    public String resetPassword(String token, String newPassword) {
        PasswordResetToken reset = passwordResetTokenRepository.findByToken(token)
                .orElseThrow(() -> new IllegalArgumentException("Invalid or expired reset token"));
        if (reset.isUsed() || reset.getExpiryDate().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Invalid or expired reset token");
        }
        User user = userRepository.findById(reset.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("Invalid or expired reset token"));
        user.setPassword(passwordEncoder.encode(newPassword));
        reset.setUsed(true);
        userRepository.save(user);
        passwordResetTokenRepository.save(reset);
        return "Password has been reset successfully.";
    }

    @Override
    @Transactional
    public AuthResponseDTO register(RegisterRequestDTO request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already registered: " + request.getEmail());
        }

        Role role = request.getRole() != null ? request.getRole() : Role.ROLE_PATIENT;

        // 1. Create base User
        User user = User.builder()
                .email(request.getEmail().toLowerCase().trim())
                .password(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName())
                .phone(request.getPhone())
                .role(role)
                .isEnabled(true)
                .build();

        User savedUser = userRepository.save(user);
        Long profileId = null;

        // 2. Create specific Role profile
        if (role == Role.ROLE_PATIENT) {
            Patient patient = Patient.builder()
                    .user(savedUser)
                    .firstName(request.getFirstName() != null ? request.getFirstName() : firstName(savedUser.getFullName()))
                    .lastName(request.getLastName() != null ? request.getLastName() : lastName(savedUser.getFullName()))
                    .dateOfBirth(parseDate(request.getDob()))
                    .bloodGroup(request.getBloodGroup())
                    .gender(request.getGender())
                    .build();
            Patient savedPatient = patientRepository.save(patient);
            profileId = savedPatient.getId();
        } else if (role == Role.ROLE_DOCTOR) {
            Doctor doctor = Doctor.builder()
                    .user(savedUser)
                    .firstName(request.getFirstName() != null ? request.getFirstName() : firstName(savedUser.getFullName()))
                    .lastName(request.getLastName() != null ? request.getLastName() : lastName(savedUser.getFullName()))
                    .specialization(request.getSpecialization() != null ? request.getSpecialization() : "General Physician")
                    .department(request.getDepartment() != null ? request.getDepartment() : "General Medicine")
                    .experienceYears(request.getExperience())
                    .consultationFee(request.getConsultationFee() != null ? request.getConsultationFee() : 500.0)
                    .isApproved(false)
                    .build();
            Doctor savedDoctor = doctorRepository.save(doctor);
            profileId = savedDoctor.getId();
        }

        // 3. Generate JWT Token
        // Doctors stay out of protected doctor endpoints until an admin approves
        // their profile. Patients and admins can use the account immediately.
        String token = role == Role.ROLE_DOCTOR
                ? null
                : jwtService.generateToken(savedUser.getEmail(), savedUser.getRole().name(), savedUser.getId());

        return AuthResponseDTO.builder()
                .token(token)
                .userId(savedUser.getId())
                .email(savedUser.getEmail())
                .fullName(savedUser.getFullName())
                .role(savedUser.getRole())
                .profileId(profileId)
                .build();
    }

    private String firstName(String fullName) {
        String[] names = fullName == null ? new String[0] : fullName.trim().split("\\s+", 2);
        return names.length == 0 ? "" : names[0];
    }

    private String lastName(String fullName) {
        String[] names = fullName == null ? new String[0] : fullName.trim().split("\\s+", 2);
        return names.length < 2 ? "" : names[1];
    }

    private LocalDate parseDate(String value) {
        return value == null || value.isBlank() ? null : LocalDate.parse(value.trim());
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponseDTO login(LoginRequestDTO request) {
        User user = userRepository.findByEmail(request.getEmail().toLowerCase().trim())
                .orElse(null);

        if (user == null || !user.isEnabled()
                || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            return null;
        }

        if (user.getRole() == Role.ROLE_DOCTOR
                && !doctorRepository.findByUserId(user.getId()).map(Doctor::isApproved).orElse(false)) {
            throw new IllegalArgumentException("Your doctor account is awaiting admin approval");
        }

        Long profileId = null;
        if (user.getRole() == Role.ROLE_PATIENT) {
            profileId = patientRepository.findByUserId(user.getId())
                    .map(Patient::getId)
                    .orElse(null);
        } else if (user.getRole() == Role.ROLE_DOCTOR) {
            profileId = doctorRepository.findByUserId(user.getId())
                    .map(Doctor::getId)
                    .orElse(null);
        }

        String token = jwtService.generateToken(user.getEmail(), user.getRole().name(), user.getId());

        return AuthResponseDTO.builder()
                .token(token)
                .userId(user.getId())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .role(user.getRole())
                .profileId(profileId)
                .build();
    }
}
