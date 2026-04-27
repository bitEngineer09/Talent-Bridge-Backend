package com.talentBridge.talentBridge.dto;

import jakarta.validation.constraints.NotNull;

public record AssignmentRequest(

        @NotNull(message = "Booking ID required")
        Long bookingId,

        Long serviceId,

        @NotNull(message = "Technician ID required")
        Long technicianId
) {}
