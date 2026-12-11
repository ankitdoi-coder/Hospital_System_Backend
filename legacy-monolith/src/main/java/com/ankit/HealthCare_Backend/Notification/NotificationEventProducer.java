package com.ankit.HealthCare_Backend.Notification;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationEventProducer {

    public static final String TOPIC = "appointment-events";

    private final KafkaTemplate<String, AppointmentNotificationEvent> kafkaTemplate;

    public void publishAppointmentEvent(AppointmentNotificationEvent event) {
        String key = String.valueOf(event.getAppointmentId());
        kafkaTemplate.send(TOPIC, key, event).whenComplete((result, ex) -> {
            if (ex != null) {
                log.error("Failed to publish {} to Kafka topic {} for appointmentId={}: {}",
                        event.getEventType(), TOPIC, key, ex.getMessage());
            } else {
                log.info("Published {} to Kafka topic={} partition={} offset={}",
                        event.getEventType(),
                        TOPIC,
                        result.getRecordMetadata().partition(),
                        result.getRecordMetadata().offset());
            }
        });
    }
}
