package org.yaroslaavl.communicationservice.broker;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;
import org.yaroslaavl.communicationservice.broker.dto.NotificationEventDto;
import org.yaroslaavl.communicationservice.broker.dto.NotificationDto;

import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
@RequiredArgsConstructor
public class CommunicationEventPublisher {

    @Value("${kafka.topics.notification}")
    private String notificationTopic;

    private final KafkaTemplate<String, NotificationEventDto> kafkaTemplate;

    public void publishCommunicationChatEvent(NotificationEventDto event) {
        log.info("Publishing communication event for notification {}", event);
        CompletableFuture<SendResult<String, NotificationEventDto>> future = kafkaTemplate.send(notificationTopic, event.notification().targetUserId(), event)
                .whenComplete((result, exception) -> {
                    if (exception != null) {
                        log.error("Failed to publish event {}",
                                event.eventID(), exception);
                    } else {
                        log.info("Event {} published successfully",
                                event.eventID());
                    }
                });
        future.orTimeout(10, TimeUnit.SECONDS).join();
    }

    public static NotificationDto startChat(String candidateId, String fullName) {
        return NotificationDto.builder()
                .targetUserId(candidateId)
                .entityType("SYSTEM")
                .notificationType("EMAIL")
                .content("chat_start")
                .contentVariables(Map.of(
                        "fullName", fullName))
                .build();
    }

    public static NotificationDto videoPin(String candidateId, String fullName) {
        return NotificationDto.builder()
                .targetUserId(candidateId)
                .entityType("SYSTEM")
                .notificationType("EMAIL")
                .content("video_pin")
                .contentVariables(Map.of(
                        "fullName", fullName))
                .build();
    }
}
