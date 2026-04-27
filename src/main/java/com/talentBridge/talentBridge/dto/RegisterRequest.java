package com.talentBridge.talentBridge.dto;

import jakarta.validation.constraints.*;

public record RegisterRequest(

        @NotBlank(message = "Name required")
        @Size(min = 3, max = 30, message = "Name must be 3-30 characters")
        String name,

        @NotBlank(message = "Phone required")
        @Pattern(regexp = "^[0-9]{10}$", message = "Invalid phone number")
        String phone,

        @Email(message = "Invalid email")
        @NotBlank(message = "Email required")
        @Size(max = 100, message = "Email too long")
        String email,

        @NotBlank(message = "Password Required")
        @Size(min = 3, max = 20, message = "Password must be 3-20 characters")
        String password
) {
}
