package com.talentBridge.talentBridge.controllers;

import com.talentBridge.talentBridge.dto.ServiceResponse;
import com.talentBridge.talentBridge.dto.common.ApiResponse;
import com.talentBridge.talentBridge.services.ServiceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/service")
@RequiredArgsConstructor
public class ServiceController {

    private final ServiceService service;

    // GET ALL OR FILTER BY CATEGORY
    @GetMapping
    public ResponseEntity<ApiResponse<List<ServiceResponse>>> getServices(
            @RequestParam(required = false) String category
    ) {

        List<ServiceResponse> responses;

        if (category != null && !category.isEmpty()) {
            responses = service.getServices(category);
        } else {
            responses = service.getAll();
        }

        return ResponseEntity.ok(
                new ApiResponse<>(true, "Services fetched", responses)
        );
    }

    // GET BY ID
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ServiceResponse>> getById(
            @PathVariable Long id
    ) {

        ServiceResponse response = service.getById(id);

        return ResponseEntity.ok(
                new ApiResponse<>(true, "Service fetched", response)
        );
    }

    // GET NEW SERVICES
    @GetMapping("/new")
    public ResponseEntity<ApiResponse<List<ServiceResponse>>> getNewServices() {
        List<ServiceResponse> responses = service.getNewServices();

        return ResponseEntity.ok(
                new ApiResponse<>(true, "New services fetched", responses)
        );
    }

    // UPDATE SERVICE WITH IMAGES
    @PutMapping(value = "/{id}", consumes = "multipart/form-data")
    public ResponseEntity<ApiResponse<ServiceResponse>> update(
            @PathVariable Long id,
            @RequestParam String name,
            @RequestParam String description,
            @RequestParam String category,
            @RequestParam Double price,
            @RequestParam Boolean isActive,
            @RequestParam(required = false) List<String> existingImageUrls,
            @RequestParam(required = false) List<MultipartFile> images
    ) {

        ServiceResponse response = service.updateWithImages(
                id,
                name,
                description,
                category,
                price,
                isActive,
                existingImageUrls,
                images
        );

        return ResponseEntity.ok(
                new ApiResponse<>(true, "Service updated", response)
        );
    }

    // DELETE SERVICE
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Service deleted", null)
        );
    }
}