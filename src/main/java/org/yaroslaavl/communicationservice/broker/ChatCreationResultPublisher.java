package org.yaroslaavl.communicationservice.broker;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.yaroslaavl.eventcontract.avro.ChatCreationResultEvent;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Component
@RequiredArgsConstructor
public class ChatCreationResultPublisher {

    @Value("${kafka.topics.chat-creation-result}")
    private String resultTopic;

    private final KafkaTemplate<String, ChatCreationResultEvent> kafkaTemplate;

    public void publish(UUID eventID, boolean isProcessed) {
        ChatCreationResultEvent result = ChatCreationResultEvent.newBuilder().setEventID(eventID.toString()).setIsProcessed(isProcessed).build();
        kafkaTemplate.send(resultTopic, eventID.toString(), result)
                .orTimeout(10, TimeUnit.SECONDS)
                .join();
    }
}