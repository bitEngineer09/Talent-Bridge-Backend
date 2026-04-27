package com.talentBridge.talentBridge.dto;

import jakarta.persistence.Column;
import jakarta.persistence.Lob;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;

public record ServiceRequest(
        @NotBlank(message = "Service name required")
        @Size(max = 30)
        String name,

        @NotBlank(message = "Service Description required")
        String description,


        @NotNull(message = "Price required")
        @Positive(message = "Price must be positive")
        Double price,

        @NotNull(message = "Active status required")
        boolean isActive,

        @NotBlank(message = "Category required")
        @Size(max = 30)
        String category

) {
}
