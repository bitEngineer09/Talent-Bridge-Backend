package com.talentBridge.talentBridge.dto;

import jakarta.validation.constraints.*;

import java.util.List;

public record CivicIssueRequest(

        @NotNull(message = "User ID required")
        Long userId,

        @NotBlank(message = "Title required")
        @Size(max = 50)
        String title,

        @NotBlank(message = "Description required")
        String description,

        @NotEmpty
        List<String> imageUrls,

        @NotBlank(message = "Location required")
        @Size(max = 100)
        String location
) {}
