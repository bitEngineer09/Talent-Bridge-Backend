package com.talentBridge.talentBridge.controllers;

import com.talentBridge.talentBridge.dto.*;
import com.talentBridge.talentBridge.dto.common.ApiResponse;
import com.talentBridge.talentBridge.dto.common.StatusUpdateRequest;
import com.talentBridge.talentBridge.services.CivicIssueService;
import com.talentBridge.talentBridge.services.CloudinaryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/civic-issues")
@RequiredArgsConstructor
public class CivicIssueController {

    private final CivicIssueService service;
    private final CloudinaryService cloudinaryService;

    // create civic issue
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<CivicIssueResponse>> create(
            @RequestParam Long userId,
            @RequestParam String title,
            @RequestParam String description,
            @RequestParam String location,
            @RequestParam List<MultipartFile> images
    ) {

        List<String> imageUrls = images.stream()
                .map(cloudinaryService::uploadFile)
                .toList();

        CivicIssueRequest dto = new CivicIssueRequest(
                userId,
                title,
                description,
                imageUrls,
                location
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(
                        true,
                        "Issue reported successfully",
                        service.create(dto)
                ));
    }

    // get all civic issues
    @GetMapping
    public ResponseEntity<ApiResponse<List<CivicIssueResponse>>> getAll() {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Issues fetched",
                        service.getAll()));
    }

    // get civic issue by id
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<CivicIssueResponse>> update(
            @PathVariable Long id,
            @Valid @RequestBody CivicIssueRequest dto) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Issue updated",
                        service.update(id, dto)));
    }

    // delete
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> delete(@PathVariable Long id) {

        service.delete(id);

        return ResponseEntity.ok(
                new ApiResponse<>(true,
                        "Issue deleted",
                        null));
    }

    // update status
    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<CivicIssueResponse>> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody StatusUpdateRequest req) {

        return ResponseEntity.ok(
                new ApiResponse<>(true,
                        "Issue status updated",
                        service.updateStatus(id, req.status())));
    }

}
