package com.healthcare.appointment.service;

import com.healthcare.appointment.client.UserClient;
import com.healthcare.appointment.dto.AppointmentDTO;
import com.healthcare.appointment.dto.AppointmentRequestDTO;
import com.healthcare.appointment.dto.AppointmentResponseDTO;
import com.healthcare.appointment.dto.DoctorDTO;
import com.healthcare.appointment.dto.PatientDTO;
import com.healthcare.appointment.entity.Appointment;
import com.healthcare.appointment.enums.AppointmentStatus;
import com.healthcare.appointment.event.AppointmentNotificationEvent;
import com.healthcare.appointment.event.NotificationEventProducer;
import com.healthcare.appointment.repository.AppointmentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AppointmentServiceImpl implements AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final UserClient userClient;
    private final NotificationEventProducer notificationEventProducer;

    @Value("${server.port:8082}")
    private String runningPort;

    @Override
    @Transactional
    public AppointmentResponseDTO createAppointment(AppointmentRequestDTO requestDTO) {
        log.info("Creating appointment on instance running on port {}", runningPort);

        PatientDTO patient = userClient.getPatientById(requestDTO.getPatientId());
        DoctorDTO doctor = userClient.getDoctorById(requestDTO.getDoctorId());

        Appointment appointment = Appointment.builder()
                .patientId(requestDTO.getPatientId())
                .doctorId(requestDTO.getDoctorId())
                .appointmentDate(requestDTO.getAppointmentDate())
                .appointmentTime(requestDTO.getAppointmentTime())
                .reasonForVisit(requestDTO.getReasonForVisit())
                .status(requestDTO.getStatus() != null ? requestDTO.getStatus() : AppointmentStatus.PENDING)
                .build();

        Appointment saved = appointmentRepository.save(appointment);
        publishBookedEvent(saved, patient, doctor);

        return mapToResponse(saved, patient, doctor);
    }

    @Override
    @Transactional(readOnly = true)
    public AppointmentResponseDTO getAppointmentById(Long id) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Appointment not found with ID: " + id));

        PatientDTO patient = userClient.getPatientById(appointment.getPatientId());
        DoctorDTO doctor = userClient.getDoctorById(appointment.getDoctorId());

        return mapToResponse(appointment, patient, doctor);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AppointmentResponseDTO> getAppointmentsByPatientId(Long patientId) {
        return appointmentRepository.findByPatientId(patientId).stream()
                .map(apt -> {
                    PatientDTO patient = userClient.getPatientById(apt.getPatientId());
                    DoctorDTO doctor = userClient.getDoctorById(apt.getDoctorId());
                    return mapToResponse(apt, patient, doctor);
                })
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<AppointmentResponseDTO> getAppointmentsByDoctorId(Long doctorId) {
        return appointmentRepository.findByDoctorId(doctorId).stream()
                .map(apt -> {
                    PatientDTO patient = userClient.getPatientById(apt.getPatientId());
                    DoctorDTO doctor = userClient.getDoctorById(apt.getDoctorId());
                    return mapToResponse(apt, patient, doctor);
                })
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public AppointmentResponseDTO updateAppointmentStatus(Long id, AppointmentStatus status) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Appointment not found with ID: " + id));

        appointment.setStatus(status);
        Appointment updated = appointmentRepository.save(appointment);

        PatientDTO patient = userClient.getPatientById(updated.getPatientId());
        DoctorDTO doctor = userClient.getDoctorById(updated.getDoctorId());
        publishStatusUpdatedEvent(updated, patient, doctor);

        return mapToResponse(updated, patient, doctor);
    }

    @Override
    @Transactional
    public AppointmentDTO bookAppointmentForUser(AppointmentDTO dto, Long userId) {
        PatientDTO patient = userClient.getPatientByUserId(userId);
        DoctorDTO doctor = userClient.getDoctorById(dto.getDoctorId());

        Appointment appointment = Appointment.builder()
                .patientId(patient.getId())
                .doctorId(doctor.getId())
                .appointmentDate(dto.getAppointmentDate())
                .appointmentTime(dto.getAppointmentTime())
                .reasonForVisit(dto.getReasonForVisit())
                .status(AppointmentStatus.PENDING)
                .build();

        Appointment saved = appointmentRepository.save(appointment);
        publishBookedEvent(saved, patient, doctor);

        return mapToFrontendDto(saved, patient, doctor);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AppointmentDTO> getPatientAppointmentsByUserId(Long userId) {
        PatientDTO patient = userClient.getPatientByUserId(userId);
        return appointmentRepository.findByPatientId(patient.getId()).stream()
                .map(apt -> {
                    DoctorDTO doctor = userClient.getDoctorById(apt.getDoctorId());
                    return mapToFrontendDto(apt, patient, doctor);
                })
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void cancelAppointment(Long id) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Appointment not found with ID: " + id));
        appointmentRepository.delete(appointment);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AppointmentDTO> getDoctorAppointmentsByUserId(Long userId, Pageable pageable) {
        DoctorDTO doctor = userClient.getDoctorByUserId(userId);
        return appointmentRepository.findByDoctorId(doctor.getId(), pageable)
                .map(apt -> {
                    PatientDTO patient = userClient.getPatientById(apt.getPatientId());
                    return mapToFrontendDto(apt, patient, doctor);
                });
    }

    @Override
    @Transactional
    public AppointmentDTO updateAppointmentStatusDto(Long id, AppointmentStatus status) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Appointment not found with ID: " + id));

        appointment.setStatus(status);
        Appointment updated = appointmentRepository.save(appointment);

        PatientDTO patient = userClient.getPatientById(updated.getPatientId());
        DoctorDTO doctor = userClient.getDoctorById(updated.getDoctorId());
        publishStatusUpdatedEvent(updated, patient, doctor);

        return mapToFrontendDto(updated, patient, doctor);
    }

    private void publishBookedEvent(Appointment saved, PatientDTO patient, DoctorDTO doctor) {
        notificationEventProducer.publishAppointmentEvent(AppointmentNotificationEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .eventType("APPOINTMENT_BOOKED")
                .appointmentId(saved.getId())
                .patientUserId(patient.getUserId() != null ? patient.getUserId() : saved.getPatientId())
                .patientEmail(patient.getEmail())
                .patientName(resolveName(patient.getFirstName(), patient.getLastName(), patient.getFullName()))
                .doctorUserId(doctor.getUserId() != null ? doctor.getUserId() : saved.getDoctorId())
                .doctorEmail(doctor.getEmail())
                .doctorName(resolveName(doctor.getFirstName(), doctor.getLastName(), doctor.getFullName()))
                .appointmentDate(String.valueOf(saved.getAppointmentDate()))
                .status(saved.getStatus().name())
                .build());
    }

    private void publishStatusUpdatedEvent(Appointment updated, PatientDTO patient, DoctorDTO doctor) {
        notificationEventProducer.publishAppointmentEvent(AppointmentNotificationEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .eventType("APPOINTMENT_STATUS_UPDATED")
                .appointmentId(updated.getId())
                .patientUserId(patient.getUserId() != null ? patient.getUserId() : updated.getPatientId())
                .patientEmail(patient.getEmail())
                .patientName(resolveName(patient.getFirstName(), patient.getLastName(), patient.getFullName()))
                .doctorUserId(doctor.getUserId() != null ? doctor.getUserId() : updated.getDoctorId())
                .doctorName(resolveName(doctor.getFirstName(), doctor.getLastName(), doctor.getFullName()))
                .appointmentDate(String.valueOf(updated.getAppointmentDate()))
                .status(updated.getStatus().name())
                .build());
    }

    private String resolveName(String first, String last, String full) {
        if (first != null && !first.isBlank()) {
            return (first + " " + (last != null ? last : "")).trim();
        }
        return full != null ? full : "User";
    }

    private AppointmentDTO mapToFrontendDto(Appointment apt, PatientDTO patient, DoctorDTO doctor) {
        return AppointmentDTO.builder()
                .id(apt.getId())
                .patientId(apt.getPatientId())
                .doctorId(apt.getDoctorId())
                .doctorFirstName(doctor.getFirstName())
                .doctorLastName(doctor.getLastName())
                .patientFirstName(patient.getFirstName())
                .patientLastName(patient.getLastName())
                .doctorSpecialty(doctor.getSpecialty() != null ? doctor.getSpecialty() : doctor.getSpecialization())
                .appointmentDate(apt.getAppointmentDate())
                .appointmentTime(apt.getAppointmentTime())
                .reasonForVisit(apt.getReasonForVisit())
                .status(apt.getStatus())
                .billingStatus("UNPAID")
                .amount(doctor.getConsultationFee() != null ? doctor.getConsultationFee().intValue() : 500)
                .profilePicture(doctor.getProfilePicture())
                .build();
    }

    private AppointmentResponseDTO mapToResponse(Appointment apt, PatientDTO patient, DoctorDTO doctor) {
        return AppointmentResponseDTO.builder()
                .id(apt.getId())
                .patientId(apt.getPatientId())
                .doctorId(apt.getDoctorId())
                .appointmentDate(apt.getAppointmentDate())
                .appointmentTime(apt.getAppointmentTime())
                .reasonForVisit(apt.getReasonForVisit())
                .status(apt.getStatus())
                .createdAt(apt.getCreatedAt())
                .patientDetails(patient)
                .doctorDetails(doctor)
                .servedByPort(runningPort)
                .build();
    }
}
