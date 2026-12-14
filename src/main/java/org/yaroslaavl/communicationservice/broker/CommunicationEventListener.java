package org.yaroslaavl.communicationservice.broker;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.yaroslaavl.eventcontract.avro.ChatCreationEvent;
import org.yaroslaavl.communicationservice.service.ChatService;

import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class CommunicationEventListener {

    private final ChatService chatService;
    private final ChatCreationResultPublisher resultPublisher;

    @KafkaListener(topics = "${kafka.topics.communication}")
    public void handleChatCreation(ChatCreationEvent event) {
        UUID applicationId = UUID.fromString(event.getChatCreationRequested().getApplicationId());
        UUID eventId = UUID.fromString(event.getEventID());

        if (chatService.checkChatExist(applicationId)) {
            resultPublisher.publish(eventId, true);
            return;
        }

        try {
            chatService.createChat(
                    event.getChatCreationRequested().getCandidateId(),
                    event.getChatCreationRequested().getRecruiterId(),
                    applicationId,
                    event.getChatCreationRequested().getFullName());
        } catch (DataIntegrityViolationException e) {
            log.error("Failed to create chat for application {}", applicationId, e);
            resultPublisher.publish(eventId, chatService.checkChatExist(applicationId));
            return;
        } catch (Exception e) {
            log.error("Failed to create chat for application {}", applicationId, e);
            resultPublisher.publish(eventId, false);
            return;
        }

        resultPublisher.publish(eventId, true);
    }
}