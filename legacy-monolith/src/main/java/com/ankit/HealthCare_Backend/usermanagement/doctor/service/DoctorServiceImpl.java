package com.ankit.HealthCare_Backend.usermanagement.doctor.service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ankit.HealthCare_Backend.client.AppointmentClient;
import com.ankit.HealthCare_Backend.client.AppointmentSummaryDTO;
import com.ankit.HealthCare_Backend.prescription.dto.PrescriptionDTO;
import com.ankit.HealthCare_Backend.usermanagement.doctor.dto.DoctorDTO;
import com.ankit.HealthCare_Backend.prescription.entity.Prescription;
import com.ankit.HealthCare_Backend.prescription.repository.PrescriptionRepository;
import com.ankit.HealthCare_Backend.usermanagement.doctor.entity.Doctor;
import com.ankit.HealthCare_Backend.usermanagement.doctor.repository.DoctorRepository;
import com.ankit.HealthCare_Backend.usermanagement.patient.dto.PatientDTO;
import com.ankit.HealthCare_Backend.usermanagement.patient.entity.Patient;
import com.ankit.HealthCare_Backend.usermanagement.patient.repository.PatientRepository;
import com.ankit.HealthCare_Backend.Exception.ResourceNotFoundException;
import com.ankit.HealthCare_Backend.Exception.UnauthorizedException;
import com.ankit.HealthCare_Backend.usermanagement.user.entity.User;
import com.ankit.HealthCare_Backend.usermanagement.user.repository.UserRepository;
import com.ankit.HealthCare_Backend.Notification.AppointmentNotificationEvent;
import com.ankit.HealthCare_Backend.Notification.NotificationEventProducer;

@Service
public class DoctorServiceImpl implements DoctorService {

    @Autowired
    private UserRepository userRepo;
    @Autowired
    private DoctorRepository doctorRepo;
    @Autowired
    private AppointmentClient appointmentClient;
    @Autowired
    private PatientRepository patientRepo;
    @Autowired
    private PrescriptionRepository prescriptionRepo;

    @Autowired
    private NotificationEventProducer notificationEventProducer;

    // Get upcoming appoinments of doctor
    @Override
    public DoctorDTO getMyProfile() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            throw new UnauthorizedException("Unauthenticated");
        }

        String email = auth.getName();
        User user = userRepo.findByEmail(email);
        if (user == null)
            throw new ResourceNotFoundException("User not found: " + email);

        Doctor doctor = doctorRepo.findByUserId(user.getId());
        if (doctor == null)
            throw new ResourceNotFoundException("Doctor profile not found for: " + email);

        DoctorDTO dto = new DoctorDTO();
        dto.setId(doctor.getId());
        dto.setFirstName(doctor.getFirstName());
        dto.setLastName(doctor.getLastName());
        dto.setSpecialty(doctor.getSpecialty());
        dto.setExperience(doctor.getExperience() == null ? null : doctor.getExperience().toString());
        dto.setApproved(doctor.isApproved());
        dto.setEmail(email);
        dto.setProfilePicture(doctor.getProfilePicture());
        dto.setAddress(doctor.getAddress());
        dto.setPhone(doctor.getPhone());
        dto.setContactNumber(doctor.getContactNumber());
        dto.setDob(doctor.getDob());

        return dto;
    }

    @Override
    @Transactional
    public DoctorDTO updateMyProfile(DoctorDTO doctorDTO) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken)
            throw new UnauthorizedException("Unauthenticated");

        String email = auth.getName();
        User user = userRepo.findByEmail(email);
        if (user == null) throw new ResourceNotFoundException("User not found: " + email);

        Doctor doctor = doctorRepo.findByUserId(user.getId());
        if (doctor == null) throw new ResourceNotFoundException("Doctor profile not found for: " + email);

        if (doctorDTO.getFirstName() != null) doctor.setFirstName(doctorDTO.getFirstName());
        if (doctorDTO.getLastName() != null) doctor.setLastName(doctorDTO.getLastName());
        if (doctorDTO.getSpecialty() != null) doctor.setSpecialty(doctorDTO.getSpecialty());
        if (doctorDTO.getExperience() != null && !doctorDTO.getExperience().isBlank()) {
            doctor.setExperience(Integer.valueOf(doctorDTO.getExperience()));
        }
        if (doctorDTO.getAddress() != null) doctor.setAddress(doctorDTO.getAddress());
        if (doctorDTO.getPhone() != null) doctor.setPhone(doctorDTO.getPhone());
        if (doctorDTO.getContactNumber() != null) doctor.setContactNumber(doctorDTO.getContactNumber());
        if (doctorDTO.getProfilePicture() != null) doctor.setProfilePicture(doctorDTO.getProfilePicture());
        if (doctorDTO.getDob() != null) doctor.setDob(doctorDTO.getDob());

        doctorRepo.save(doctor);

        DoctorDTO response = new DoctorDTO();
        response.setId(doctor.getId());
        response.setFirstName(doctor.getFirstName());
        response.setLastName(doctor.getLastName());
        response.setSpecialty(doctor.getSpecialty());
        response.setExperience(doctor.getExperience() == null ? null : doctor.getExperience().toString());
        response.setApproved(doctor.isApproved());
        response.setEmail(email);
        response.setProfilePicture(doctor.getProfilePicture());
        response.setAddress(doctor.getAddress());
        response.setPhone(doctor.getPhone());
        response.setContactNumber(doctor.getContactNumber());
        response.setDob(doctor.getDob());
        return response;
    }

    // Get all patients who have appointments with this doctor
    @Override
    public Page<PatientDTO> getMyPatients(Pageable pageable, Long userId) {
        Doctor doctor = doctorRepo.findByUserId(userId);
        if (doctor == null) {
            throw new ResourceNotFoundException("No doctor profile found for user id: " + userId);
        }

        List<AppointmentSummaryDTO> appointments = appointmentClient.getAppointmentsByDoctorId(doctor.getId());
        List<Long> patientIds = appointments.stream()
                .map(AppointmentSummaryDTO::getPatientId)
                .distinct()
                .collect(Collectors.toList());

        List<PatientDTO> patients = patientRepo.findAllById(patientIds).stream()
                .map(this::convertToPatientDto)
                .collect(Collectors.toList());

        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), patients.size());
        List<PatientDTO> pageContent = start >= patients.size() ? List.of() : patients.subList(start, end);
        return new org.springframework.data.domain.PageImpl<>(pageContent, pageable, patients.size());
    }

    // createPrescription
    @Override
    public PrescriptionDTO createPrescription(PrescriptionDTO prescriptionDTO) {
        AppointmentSummaryDTO appointment = appointmentClient.getAppointmentById(prescriptionDTO.getAppointmentId());
        if (appointment == null) {
            throw new ResourceNotFoundException(
                    "Appointment not found with id: " + prescriptionDTO.getAppointmentId());
        }

        Prescription prescription = new Prescription();
        prescription.setAppointmentId(appointment.getId());
        prescription.setDosages(prescriptionDTO.getDosages());
        prescription.setMedicationDetails(prescriptionDTO.getMedicationDetails());
        Prescription savedPrescription = prescriptionRepo.save(prescription);
        return convertToPrescriptionDto(savedPrescription, appointment);
    }

    private PatientDTO convertToPatientDto(Patient patient) {
        PatientDTO dto = new PatientDTO();
        dto.setId(patient.getId());
        dto.setFirstName(patient.getFirstName());
        dto.setLastName(patient.getLastName());
        dto.setDob(patient.getDob());
        dto.setContactNumber(patient.getContactNumber());
        // Set email if user exists
        if (patient.getUser() != null) dto.setEmail(userRepo.findEmailById(patient.getUser().getId()));
        //sets the pfp
        dto.setProfilePicture(patient.getProfilePicture());
        return dto;
        
    }   

    private PrescriptionDTO convertToPrescriptionDto(Prescription prescription, AppointmentSummaryDTO appointment) {
        PrescriptionDTO dto = new PrescriptionDTO();
        dto.setId(prescription.getId());
        dto.setAppointmentId(prescription.getAppointmentId());
        dto.setDosages(prescription.getDosages());
        dto.setMedicationDetails(prescription.getMedicationDetails());
        if (appointment != null && appointment.getDoctorId() != null) {
            doctorRepo.findById(appointment.getDoctorId()).ifPresent(doctor -> {
                dto.setDoctorFirstName(doctor.getFirstName());
                dto.setDoctorLastName(doctor.getLastName());
            });
        }
        return dto;
    }

    @Override
    public List<PrescriptionDTO> getMyPrescriptions(Long userId) {
        Doctor doctor = doctorRepo.findByUserId(userId);
        if (doctor == null) {
            throw new ResourceNotFoundException("No doctor profile found for user id: " + userId);
        }

        List<AppointmentSummaryDTO> doctorAppointments = appointmentClient.getAppointmentsByDoctorId(doctor.getId());

        return doctorAppointments.stream()
                .flatMap(appointment -> prescriptionRepo.findByAppointmentId(appointment.getId()).stream()
                        .map(prescription -> convertToPrescriptionDtoWithPatient(prescription, appointment)))
                .collect(Collectors.toList());
    }

    private PrescriptionDTO convertToPrescriptionDtoWithPatient(Prescription prescription, AppointmentSummaryDTO appointment) {
        PrescriptionDTO dto = new PrescriptionDTO();
        dto.setId(prescription.getId());
        dto.setAppointmentId(prescription.getAppointmentId());
        if (appointment != null && appointment.getPatientId() != null) {
            patientRepo.findById(appointment.getPatientId()).ifPresent(patient -> {
                dto.setPatientId(patient.getId());
                dto.setPatientFirstName(patient.getFirstName());
                dto.setPatientLastName(patient.getLastName());
            });
        }
        if (appointment != null && appointment.getDoctorId() != null) {
            doctorRepo.findById(appointment.getDoctorId()).ifPresent(doctor -> {
                dto.setDoctorFirstName(doctor.getFirstName());
                dto.setDoctorLastName(doctor.getLastName());
            });
        }
        dto.setDosages(prescription.getDosages());
        dto.setMedicationDetails(prescription.getMedicationDetails());
        dto.setCreatedAt(prescription.getCreatedAt());
        return dto;
    }

}
