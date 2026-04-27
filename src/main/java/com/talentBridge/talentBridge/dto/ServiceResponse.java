package com.talentBridge.talentBridge.dto;

import java.util.List;

public record ServiceResponse(
        Long id,
        String name,
        String description,
        Double price,
        Boolean isActive,
        List<String> imageUrls,
        String category,
        String technicianName,
        String technicianPhone
) {}
