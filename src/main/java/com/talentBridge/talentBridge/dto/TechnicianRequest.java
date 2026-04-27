package com.talentBridge.talentBridge.dto;

import jakarta.validation.constraints.*;

public record TechnicianRequest(

        @NotBlank(message = "Name required")
        @Size(max = 30)
        String name,

        @Pattern(regexp = "^[0-9]{10}$",
                message = "Phone must be 10 digits")
        String phone,

        @NotBlank(message = "Specialization required")
        @Size(max = 30)
        String specialization,

        @NotNull
        Boolean isAvailable,

        @NotBlank(message = "Email required")
        @Email(message = "Invalid email")
        String email,

        @NotBlank(message = "Password required")
        @Size(min = 6, message = "Password must be at least 6 chars")
        String password

) {}