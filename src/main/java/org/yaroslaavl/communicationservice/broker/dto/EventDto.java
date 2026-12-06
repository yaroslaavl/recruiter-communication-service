package org.yaroslaavl.communicationservice.broker.dto;

import java.util.UUID;

public record EventDto(
        UUID eventID,
        NotificationDto notification
) { }