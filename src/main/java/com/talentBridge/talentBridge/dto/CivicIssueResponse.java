package com.talentBridge.talentBridge.dto;

import com.talentBridge.talentBridge.entity.CivicIssue;

import java.util.List;

public record CivicIssueResponse(
        Long id,
        Long userId,
        String title,
        String description,
        List<String> imageUrls,
        String location,
        CivicIssue.Status status,

        String technicianName,
        String technicianPhone
) {}
