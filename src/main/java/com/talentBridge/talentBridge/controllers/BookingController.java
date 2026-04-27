package com.talentBridge.talentBridge.controllers;

import com.talentBridge.talentBridge.dto.*;
import com.talentBridge.talentBridge.dto.common.ApiResponse;
import com.talentBridge.talentBridge.dto.common.StatusUpdateRequest;
import com.talentBridge.talentBridge.services.BookingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService service;

    // create
    @PostMapping
    public ResponseEntity<ApiResponse<BookingResponse>> create(
            @Valid @RequestBody BookingRequest dto) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(
                        true,
                        "Booking created",
                        service.create(dto)));
    }

    // get my bookings
    @GetMapping("/my")
    public ResponseEntity<ApiResponse<List<BookingResponse>>> getMyBookings() {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "My bookings fetched",
                        service.getMyBookings()));
    }

    // get all
    @GetMapping
    public ResponseEntity<ApiResponse<List<BookingResponse>>> getAll() {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Bookings fetched",
                        service.getAll()));
    }

    // update
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<BookingResponse>> update(
            @PathVariable Long id,
            @Valid @RequestBody BookingRequest dto) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Booking updated",
                        service.update(id, dto)));
    }

    // delete
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> delete(@PathVariable Long id) {

        service.delete(id);

        return ResponseEntity.ok(
                new ApiResponse<>(true,
                        "Booking deleted",
                        null));
    }

    // partial update
    @Transactional
    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<BookingResponse>> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody StatusUpdateRequest req) {

        return ResponseEntity.ok(
                new ApiResponse<>(true,
                        "Booking status updated",
                        service.updateStatus(id, req.status())));
    }

}
