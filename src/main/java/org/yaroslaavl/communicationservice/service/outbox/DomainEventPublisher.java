package org.yaroslaavl.communicationservice.service.outbox;

import app.eventcontract.util.AvroRecordFields;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.yaroslaavl.eventcontract.avro.Notification;
import org.yaroslaavl.communicationservice.database.entity.Outbox;
import org.yaroslaavl.communicationservice.database.repository.OutboxRepository;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DomainEventPublisher {

    private final OutboxRepository repository;
    private final ObjectMapper objectMapper;

    public void saveEvent(Notification notification) {

        try {
            repository.save(Outbox.builder()
                    .payload(objectMapper.writeValueAsString(AvroRecordFields.fromAvroRecordtoMap(notification)))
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
