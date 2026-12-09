package org.yaroslaavl.communicationservice.broker;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.yaroslaavl.communicationservice.broker.dto.ChatCreationResultEventDto;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Component
@RequiredArgsConstructor
public class ChatCreationResultPublisher {

    @Value("${kafka.topics.chat-creation-result}")
    private String resultTopic;

    private final KafkaTemplate<String, ChatCreationResultEventDto> kafkaTemplate;

    public void publish(UUID eventID, boolean isProcessed) {
        ChatCreationResultEventDto result = new ChatCreationResultEventDto(eventID, isProcessed);
        kafkaTemplate.send(resultTopic, eventID.toString(), result)
                .orTimeout(10, TimeUnit.SECONDS)
                .join();
    }
}