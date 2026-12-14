package com.ankit.HealthCare_Backend.usermanagement.patient.service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.security.core.Authentication;

import com.ankit.HealthCare_Backend.client.AppointmentClient;
import com.ankit.HealthCare_Backend.client.AppointmentSummaryDTO;
import com.ankit.HealthCare_Backend.billing.entity.Billing;
import com.ankit.HealthCare_Backend.billing.repository.BillingRepository;
import com.ankit.HealthCare_Backend.core.enums.BillingStatus;
import com.ankit.HealthCare_Backend.prescription.dto.PrescriptionDTO;
import com.ankit.HealthCare_Backend.prescription.entity.Prescription;
import com.ankit.HealthCare_Backend.prescription.repository.PrescriptionRepository;
import com.ankit.HealthCare_Backend.usermanagement.doctor.dto.DoctorDTO;
import com.ankit.HealthCare_Backend.usermanagement.doctor.entity.Doctor;
import com.ankit.HealthCare_Backend.usermanagement.doctor.repository.DoctorRepository;
import com.ankit.HealthCare_Backend.usermanagement.patient.dto.PatientDTO;
import com.ankit.HealthCare_Backend.usermanagement.patient.entity.Patient;
import com.ankit.HealthCare_Backend.usermanagement.patient.repository.PatientRepository;
import com.ankit.HealthCare_Backend.Exception.ResourceNotFoundException;
import com.ankit.HealthCare_Backend.Exception.UnauthorizedException;
import com.ankit.HealthCare_Backend.usermanagement.user.entity.User;
import com.ankit.HealthCare_Backend.usermanagement.user.repository.UserRepository;

import lombok.extern.slf4j.Slf4j;

import com.ankit.HealthCare_Backend.Notification.AppointmentNotificationEvent;
import com.ankit.HealthCare_Backend.Notification.NotificationEventProducer;

@Service
@Slf4j
public class PatientServiceImpl implements PatientService {

    @Autowired
    DoctorRepository doctorRepo;

    @Autowired
    AppointmentClient appointmentClient;

    @Autowired
    private PatientRepository patientRepo;

    @Autowired
    private UserRepository userRepo;

    @Autowired
    private PrescriptionRepository prescriptionRepo;

    @Autowired
    private NotificationEventProducer notificationEventProducer;

    @Autowired
    private BillingRepository billingRepo;

    // Get All Doctors
    @Override
    public List<DoctorDTO> getAllDoctors() {
        return doctorRepo.findAll()
                .stream()
                .filter(Doctor::isApproved) // Only show approved doctors!
                .map(this::convertToDoctorDto)
                .collect(Collectors.toList());
    }

    // Convert Doctor Entity Data to DoctorDTO Data
    private DoctorDTO convertToDoctorDto(Doctor doctor) {
        DoctorDTO dto = new DoctorDTO();
        dto.setId(doctor.getId());
        dto.setFirstName(doctor.getFirstName());
        dto.setLastName(doctor.getLastName());
        dto.setSpecialty(doctor.getSpecialty());
        dto.setApproved(doctor.isApproved());
        dto.setEmail(doctor.getUser().getEmail());
        dto.setExperience(doctor.getExperience() == null ? null : doctor.getExperience().toString());
        dto.setProfilePicture(doctor.getProfilePicture());
        // Add other fields as needed
        return dto;
    }

    // get Prescription
    @Override
    public List<PrescriptionDTO> getMyPrescriptions(Long userId) {
        Patient patient = patientRepo.findByUserId(userId);
        if (patient == null) {
            throw new ResourceNotFoundException("No patient profile found for user id: " + userId);
        }

        List<AppointmentSummaryDTO> appointments = appointmentClient.getAppointmentsByPatientId(patient.getId());
        return appointments.stream()
                .flatMap(appointment -> prescriptionRepo.findByAppointmentId(appointment.getId()).stream()
                        .map(prescription -> convertToPrescriptionDto(prescription, appointment, patient)))
                .collect(Collectors.toList());
    }

    private PrescriptionDTO convertToPrescriptionDto(Prescription prescription, AppointmentSummaryDTO appointment, Patient patient) {
        PrescriptionDTO dto = new PrescriptionDTO();
        dto.setId(prescription.getId());
        dto.setAppointmentId(prescription.getAppointmentId());
        dto.setPatientId(patient.getId());
        dto.setPatientFirstName(patient.getFirstName());
        dto.setPatientLastName(patient.getLastName());
        doctorRepo.findById(appointment.getDoctorId()).ifPresent(doctor -> {
            dto.setDoctorFirstName(doctor.getFirstName());
            dto.setDoctorLastName(doctor.getLastName());
        });
        dto.setMedicationDetails(prescription.getMedicationDetails());
        dto.setDosages(prescription.getDosages());
        dto.setCreatedAt(prescription.getCreatedAt());
        return dto;
    }

    // get profile info
    @Override
    public PatientDTO getMyProfile() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            throw new UnauthorizedException("Unauthenticated");
        }

        String email = auth.getName();
        User user = userRepo.findByEmail(email);
        if (user == null) {
            throw new ResourceNotFoundException("User not found: " + email);
        }

        Patient patient = patientRepo.findByUserId(user.getId());
        if (patient == null) {
            throw new ResourceNotFoundException("No patient profile found for user: " + email);
        }

        return convertToPatientDto(patient);
    }

    // Make Payment
    @Override
    @Transactional
    public void makePayment(Long appointmentId) {
        AppointmentSummaryDTO appointment = appointmentClient.getAppointmentById(appointmentId);
        if (appointment == null) {
            throw new ResourceNotFoundException("Appointment not found with id: " + appointmentId);
        }

        Billing billing = billingRepo.findAll().stream()
                .filter(b -> b.getAppointmentId().equals(appointmentId))
                .findFirst().orElse(null);

        if (billing == null) {
            billing = new Billing();
            billing.setAppointmentId(appointmentId);
            billing.setAmount(500);
            billing.setBilling_status(BillingStatus.PAID);
        } else {
            billing.setBilling_status(BillingStatus.PAID);
        }

        billingRepo.save(billing);
    }

    private PatientDTO convertToPatientDto(Patient patient) {
        PatientDTO dto = new PatientDTO();
        dto.setId(patient.getId());
        dto.setUserId(patient.getUser().getId());
        dto.setFirstName(patient.getFirstName());
        dto.setLastName(patient.getLastName());
        dto.setContactNumber(patient.getContactNumber());
        dto.setDob(patient.getDob());
        dto.setProfilePicture(patient.getProfilePicture());
        dto.setEmail(patient.getUser().getEmail());
        dto.setAddress(patient.getAddress());
        return dto;
    }

    // update Patient Profile data
    @Override
    @Transactional
    public PatientDTO updateProfile(PatientDTO patientDTO, String email) {
        User user = userRepo.findByEmail(email);
        if (user == null) {
            throw new ResourceNotFoundException("User not found: " + email);
        }
        Patient patient = patientRepo.findByUserId(user.getId());
        if (patient == null) {
            throw new ResourceNotFoundException("No patient profile found for user: " + email);
        }

        // Update fields if provided
        if (patientDTO.getFirstName() != null)
            patient.setFirstName(patientDTO.getFirstName());
        if (patientDTO.getLastName() != null)
            patient.setLastName(patientDTO.getLastName());
        if (patientDTO.getContactNumber() != null)
            patient.setContactNumber(patientDTO.getContactNumber());
        if (patientDTO.getDob() != null)
            patient.setDob(patientDTO.getDob());
        if (patientDTO.getAddress() != null)
            patient.setAddress(patientDTO.getAddress());
        if (patientDTO.getProfilePicture() != null)
            patient.setProfilePicture(patientDTO.getProfilePicture());

        Patient updatedPatient = patientRepo.save(patient);
        return convertToPatientDto(updatedPatient);
    }

}
