package com.talentBridge.talentBridge.dto;

import com.talentBridge.talentBridge.model.AssignmentStatus;

import java.time.LocalDateTime;

public record AssignmentResponse(

        Long id,
        Long bookingId,
        Long technicianId,

        String customerName,
        String customerPhone,
        String customerAddress,

        String serviceName,

        AssignmentStatus assignmentStatus,
        LocalDateTime assignAt

) {
}
