package org.yaroslaavl.communicationservice.broker;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.yaroslaavl.communicationservice.broker.dto.ChatCreationEventDto;
import org.yaroslaavl.communicationservice.service.ChatService;

import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class CommunicationEventListener {

    private final ChatService chatService;
    private final ChatCreationResultPublisher resultPublisher;

    @KafkaListener(topics = "${kafka.topics.communication}")
    public void handleChatCreation(ChatCreationEventDto event) {
        UUID applicationId = event.chatCreationRequested().applicationId();

        if (chatService.checkChatExist(applicationId)) {
            resultPublisher.publish(event.eventID(), true);
            return;
        }

        try {
            chatService.createChat(
                    event.chatCreationRequested().candidateId(),
                    event.chatCreationRequested().recruiterId(),
                    applicationId,
                    event.chatCreationRequested().fullName());
        } catch (DataIntegrityViolationException e) {
            log.error("Failed to create chat for application {}", applicationId, e);
            resultPublisher.publish(event.eventID(), chatService.checkChatExist(applicationId));
            return;
        } catch (Exception e) {
            log.error("Failed to create chat for application {}", applicationId, e);
            resultPublisher.publish(event.eventID(), false);
            return;
        }

        resultPublisher.publish(event.eventID(), true);
    }
}