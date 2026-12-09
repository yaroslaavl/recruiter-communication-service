package org.yaroslaavl.communicationservice.broker.dto;

import java.util.UUID;

public record ChatCreationRequested(
        UUID applicationId,
        String candidateId,
        String recruiterId,
        String fullName
) { }
