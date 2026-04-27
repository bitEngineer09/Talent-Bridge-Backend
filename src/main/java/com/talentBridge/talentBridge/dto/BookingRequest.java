package com.talentBridge.talentBridge.dto;

import jakarta.validation.constraints.*;

public record BookingRequest(

        @NotBlank(message = "Address required")
        String address,

        String notes,

        String paymentMethod

) {
}
