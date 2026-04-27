package com.talentBridge.talentBridge.dto;

import jakarta.validation.constraints.NotNull;

public record CivicIssueAssignmentRequest(

        @NotNull(message = "Civic issue ID required")
        Long civicIssueId,

        @NotNull(message = "Technician ID required")
        Long technicianId
) {}
