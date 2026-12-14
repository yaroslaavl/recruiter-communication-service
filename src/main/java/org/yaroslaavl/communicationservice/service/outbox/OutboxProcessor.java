package org.yaroslaavl.communicationservice.service.outbox;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.yaroslaavl.communicationservice.broker.CommunicationEventPublisher;
import org.yaroslaavl.eventcontract.avro.NotificationEvent;
import org.yaroslaavl.eventcontract.avro.Notification;
import org.yaroslaavl.communicationservice.database.repository.OutboxRepository;

@Service
@RequiredArgsConstructor
public class OutboxProcessor {

    private final CommunicationEventPublisher publisher;
    private final OutboxRepository repository;
    private final ObjectMapper objectMapper;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void process(DomainEventPublisher.OutboxEvent event) {
        try {
            var notification = objectMapper.readValue(
                    event.payload(),
                    Notification.class
            );

            publisher.publishCommunicationChatEvent(
                    NotificationEvent.newBuilder()
                            .setEventID(event.eventID().toString())
                            .setNotification(notification)
                            .build()
            );

            repository.deleteById(event.eventID());
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }
}
