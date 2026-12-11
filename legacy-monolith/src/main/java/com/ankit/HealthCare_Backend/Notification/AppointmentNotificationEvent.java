package com.ankit.HealthCare_Backend.Notification;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AppointmentNotificationEvent {
    private String eventId;
    private String eventType; // APPOINTMENT_BOOKED | APPOINTMENT_STATUS_UPDATED
    private Long appointmentId;
    private Long patientUserId;
    private String patientEmail;
    private String patientName;
    private Long doctorUserId;
    private String doctorEmail;
    private String doctorName;
    private String appointmentDate;
    private String status;
}
