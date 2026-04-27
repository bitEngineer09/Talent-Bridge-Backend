package com.talentBridge.talentBridge.dto;

public record TechnicianResponse(
        Long id,
        String name,
        String phone,
        String specialization,
        Boolean isAvailable
) {
}
