package com.talentBridge.talentBridge.dto.common;

import jakarta.validation.constraints.NotNull;

public record StatusUpdateRequest(
        @NotNull(message = "Status required")
        String status
) {}
