package com.talentBridge.talentBridge.dto;

import com.talentBridge.talentBridge.model.BookingStatus;

import java.time.LocalDateTime;
import java.util.List;

public record BookingResponse(
        Long id,
        Long userId,
        String address,
        String notes,
        BookingStatus bookingStatus,
        LocalDateTime bookingDate,
        String paymentMethod,
        Double totalAmount,
        List<ServiceResponse> services
) {}
