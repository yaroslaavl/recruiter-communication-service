package org.yaroslaavl.communicationservice.broker.dto;

import java.util.UUID;

public record ChatCreationEventDto(
        UUID eventID,
        ChatCreationRequested chatCreationRequested
) { }