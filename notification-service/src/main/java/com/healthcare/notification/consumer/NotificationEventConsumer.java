package com.healthcare.notification.consumer;

import com.healthcare.notification.entity.NotificationType;
import com.healthcare.notification.event.AppointmentNotificationEvent;
import com.healthcare.notification.service.NotificationQueryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.DltHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.retry.annotation.Backoff;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationEventConsumer {

    private final NotificationQueryService notificationQueryService;
    private final JavaMailSender mailSender;

    @KafkaListener(topics = "appointment-events", groupId = "notification-inapp-group")
    public void handleInAppNotification(
            AppointmentNotificationEvent event,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            @Header(KafkaHeaders.OFFSET) long offset) {

        log.info("[Kafka In-App] Consumed {} for appointmentId={} (partition={}, offset={})",
                event.getEventType(), event.getAppointmentId(), partition, offset);

        if ("APPOINTMENT_BOOKED".equals(event.getEventType())) {
            notificationQueryService.createAndPush(
                    event.getPatientUserId(),
                    "Your Appointment Booked with Doctor :" + event.getDoctorName(),
                    event.getDoctorUserId(),
                    NotificationType.APPOINTMENT
            );
            notificationQueryService.createAndPush(
                    event.getDoctorUserId(),
                    "You have new Appointment from Patient :" + event.getPatientName(),
                    event.getPatientUserId(),
                    NotificationType.APPOINTMENT
            );
        } else if ("APPOINTMENT_STATUS_UPDATED".equals(event.getEventType())) {
            notificationQueryService.createAndPush(
                    event.getPatientUserId(),
                    "Your appointment status has been updated to: " + event.getStatus()
                            + " by Dr. " + event.getDoctorName(),
                    event.getDoctorUserId(),
                    NotificationType.APPOINTMENT
            );
        }
    }

    @RetryableTopic(
            attempts = "3",
            backoff = @Backoff(delay = 2000, multiplier = 2.0),
            dltTopicSuffix = "-dlt"
    )
    @KafkaListener(topics = "appointment-events", groupId = "notification-email-group")
    public void handleEmailNotification(AppointmentNotificationEvent event) {
        log.info("[Kafka Email] Processing email for {} appointmentId={}",
                event.getEventType(), event.getAppointmentId());

        if ("APPOINTMENT_BOOKED".equals(event.getEventType())) {
            sendEmail(
                    event.getPatientEmail(),
                    "Appointment Confirmation",
                    "Dear " + event.getPatientName() + ",\n\nYour appointment with Dr. "
                            + event.getDoctorName() + " has been booked for "
                            + event.getAppointmentDate() + ".\n\nThank you for choosing our healthcare services."
            );
            sendEmail(
                    event.getDoctorEmail(),
                    "New Appointment",
                    "Dear Dr. " + event.getDoctorName()
                            + ",\n\nYou have a new appointment with Patient "
                            + event.getPatientName() + " scheduled for "
                            + event.getAppointmentDate() + ".\n\nPlease check your dashboard for more details."
            );
        } else if ("APPOINTMENT_STATUS_UPDATED".equals(event.getEventType())) {
            sendEmail(
                    event.getPatientEmail(),
                    "Appointment Status Update",
                    "Dear " + event.getPatientName()
                            + ",\n\nYour appointment on " + event.getAppointmentDate()
                            + " with Dr. " + event.getDoctorName()
                            + " has been updated to: " + event.getStatus()
                            + ".\n\nPlease check your dashboard for more details."
            );
        }
    }

    @DltHandler
    public void handleEmailDlt(
            AppointmentNotificationEvent event,
            @Header(KafkaHeaders.RECEIVED_TOPIC) String topic) {
        log.error("[Kafka DLT] Email delivery exhausted retries on topic={} for appointmentId={} (eventId={})",
                topic, event.getAppointmentId(), event.getEventId());
    }

    private void sendEmail(String to, String subject, String body) {
        if (to == null || to.isBlank()) {
            return;
        }
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject(subject);
        message.setText(body);
        mailSender.send(message);
    }
}
