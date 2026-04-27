package com.talentBridge.talentBridge.controllers;

import com.talentBridge.talentBridge.dto.common.ApiResponse;
import com.talentBridge.talentBridge.services.CloudinaryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/images")
@RequiredArgsConstructor
public class ImageUploadController {

    private final CloudinaryService service;

    @PostMapping("/upload")
    public ResponseEntity<ApiResponse<String>> uploadImage(
            @RequestParam("file") MultipartFile file) {

        String url = service.uploadFile(file);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(
                        true,
                        "Image uploaded successfully",
                        url
                ));
    }
}
