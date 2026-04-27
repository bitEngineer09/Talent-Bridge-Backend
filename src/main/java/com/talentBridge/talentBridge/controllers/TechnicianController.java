package com.talentBridge.talentBridge.controllers;

import com.talentBridge.talentBridge.dto.common.ApiResponse;
import com.talentBridge.talentBridge.dto.*;
import com.talentBridge.talentBridge.services.TechnicianService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/technicians")
@RequiredArgsConstructor
public class TechnicianController {

    private final TechnicianService service;

    // create
    @PostMapping
    public ResponseEntity<ApiResponse<TechnicianResponse>> create(
            @Valid @RequestBody TechnicianRequest dto) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(
                        true,
                        "Technician created",
                        service.create(dto)));
    }

    // get all
    @GetMapping
    public ResponseEntity<ApiResponse<List<TechnicianResponse>>> getAll() {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Technicians fetched",
                        service.getAll()));
    }

    // update
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<TechnicianResponse>> update(
            @PathVariable Long id,
            @Valid @RequestBody TechnicianRequest dto) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Technician updated",
                        service.update(id, dto)));
    }

    // delete
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> delete(@PathVariable Long id) {

        service.delete(id);

        return ResponseEntity.ok(
                new ApiResponse<>(true,
                        "Technician deleted",
                        null));
    }
}
