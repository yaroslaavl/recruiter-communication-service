package org.yaroslaavl.communicationservice.service.outbox;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.yaroslaavl.communicationservice.broker.dto.NotificationDto;
import org.yaroslaavl.communicationservice.database.entity.Outbox;
import org.yaroslaavl.communicationservice.database.repository.OutboxRepository;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DomainEventPublisher {

    private final OutboxRepository repository;
    private final ObjectMapper objectMapper;

    public void saveEvent(NotificationDto notification) {

        try {
            repository.save(Outbox.builder()
                    .payload(objectMapper.writeValueAsString(notification))
                    .attemptCount(1)
                    .build());
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    public record OutboxEvent(
            @NotNull UUID eventID,
            @NotNull String payload
    ){}
}
