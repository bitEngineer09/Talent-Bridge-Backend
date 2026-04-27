package com.talentBridge.talentBridge.dto;

import com.talentBridge.talentBridge.entity.CivicIssue;

import java.time.LocalDateTime;

public record CivicIssueAssignmentResponse(
        Long id,
        Long civicIssueId,
        Long technicianId,

        String technicianName,
        String technicianPhone,

        CivicIssue.Status status,
        LocalDateTime assignedAt
) {}
