package com.talentBridge.talentBridge.controllers;

import com.talentBridge.talentBridge.dto.*;
import com.talentBridge.talentBridge.dto.common.ApiResponse;
import com.talentBridge.talentBridge.dto.common.StatusUpdateRequest;
import com.talentBridge.talentBridge.entity.Technician;
import com.talentBridge.talentBridge.entity.User;
import com.talentBridge.talentBridge.repository.TechnicianRepository;
import com.talentBridge.talentBridge.repository.UserRepository;
import com.talentBridge.talentBridge.services.AssignmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;

@RestController
@RequestMapping("/api/assignments")
@RequiredArgsConstructor
public class AssignmentController {

    private final AssignmentService service;
    private final UserRepository userRepository;
    private final TechnicianRepository technicianRepository;

    // create
    @PostMapping
    public ResponseEntity<ApiResponse<AssignmentResponse>> create(
            @Valid @RequestBody AssignmentRequest dto) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(
                        true,
                        "Technician assigned successfully",
                        service.create(dto)));
    }

    // get all
    @GetMapping
    public ResponseEntity<ApiResponse<List<AssignmentResponse>>> getAll() {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Assignments fetched",
                        service.getAll()));
    }

    // delete
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> delete(@PathVariable Long id) {

        service.delete(id);

        return ResponseEntity.ok(
                new ApiResponse<>(true,
                        "Assignment deleted",
                        null));
    }

    // update
    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<AssignmentResponse>> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody StatusUpdateRequest req) {

        return ResponseEntity.ok(
                new ApiResponse<>(true,
                        "Assignment status updated",
                        service.updateStatus(id, req.status())));
    }


    @GetMapping("/my")
    public ResponseEntity<ApiResponse<List<AssignmentResponse>>> myAssignments() {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Technician tech = technicianRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Technician not found"));

        return ResponseEntity.ok(
                new ApiResponse<>(true,
                        "My assignments",
                        service.getByTechnician(tech.getId()))
        );
    }


    // accept assignment
    @PatchMapping("/{id}/accept")
    public ResponseEntity<ApiResponse<AssignmentResponse>> acceptAssignment(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Assignment accepted",
                        service.updateStatus(id, "IN_PROGRESS")
                )
        );
    }

    // complete assignment
    @PatchMapping("/{id}/complete")
    public ResponseEntity<ApiResponse<AssignmentResponse>> completeAssignment(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Assignment completed",
                        service.updateStatus(id, "COMPLETED")
                )
        );
    }

}
