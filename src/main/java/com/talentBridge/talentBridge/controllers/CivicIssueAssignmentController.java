package com.talentBridge.talentBridge.controllers;

import com.talentBridge.talentBridge.dto.*;
import com.talentBridge.talentBridge.dto.common.ApiResponse;
import com.talentBridge.talentBridge.services.CivicIssueAssignmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/civic-issue-assignments")
@RequiredArgsConstructor
public class CivicIssueAssignmentController {

    private final CivicIssueAssignmentService service;

    // create
    @PostMapping
    public ResponseEntity<ApiResponse<CivicIssueAssignmentResponse>> create(
            @Valid @RequestBody CivicIssueAssignmentRequest dto) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(
                        true,
                        "Technician assigned to issue",
                        service.create(dto)));
    }

    // get all
    @GetMapping
    public ResponseEntity<ApiResponse<List<CivicIssueAssignmentResponse>>> getAll() {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Assignments fetched",
                        service.getAll()));
    }

    // delete
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> delete(
            @PathVariable Long id) {

        service.delete(id);

        return ResponseEntity.ok(
                new ApiResponse<>(true,
                        "Assignment deleted",
                        null));
    }
}
