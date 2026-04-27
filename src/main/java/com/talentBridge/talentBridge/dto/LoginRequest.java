package com.talentBridge.talentBridge.dto;

import jakarta.validation.constraints.*;

public record LoginRequest(
        @Email(message = "Invalid email")
        @NotBlank(message = "Email Required")
        @Size(max = 100, message = "Email too long")
        String email,

        @NotBlank(message = "Password Required")
        @Size(min = 3, max = 20, message = "Password must be 3-20 characters")
        String password
) {
}
