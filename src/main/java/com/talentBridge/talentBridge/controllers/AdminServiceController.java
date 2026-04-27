package com.talentBridge.talentBridge.controllers;

import com.talentBridge.talentBridge.dto.ServiceResponse;
import com.talentBridge.talentBridge.services.ServiceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/admin/services")
@RequiredArgsConstructor
public class AdminServiceController {

    private final ServiceService serviceService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ServiceResponse createService(
            @RequestParam String name,
            @RequestParam String description,
            @RequestParam String category,
            @RequestParam Double price,
            @RequestParam Boolean isActive,
            @RequestParam(required = false) List<MultipartFile> images
    ) {

        if (images != null && images.size() > 3) {
            throw new RuntimeException("Maximum 3 images allowed");
        }

        return serviceService.createWithImages(
                name, description, category, price, isActive, images
        );
    }

}
