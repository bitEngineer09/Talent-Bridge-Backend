package com.talentBridge.talentBridge.services;

import com.talentBridge.talentBridge.dto.ServiceRequest;
import com.talentBridge.talentBridge.dto.ServiceResponse;
import com.talentBridge.talentBridge.entity.ServiceImage;
import com.talentBridge.talentBridge.exception.DuplicateResourceException;
import com.talentBridge.talentBridge.exception.ResourceNotFoundException;
import com.talentBridge.talentBridge.repository.ServiceRepository;
import lombok.RequiredArgsConstructor;
import com.talentBridge.talentBridge.entity.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@org.springframework.stereotype.Service
@RequiredArgsConstructor
public class ServiceService {

    private final ServiceRepository serviceRepository;
    private final CloudinaryService cloudinaryService;

    /*
    =========================
    CREATE SERVICE WITH IMAGES
    =========================
    */
    @Transactional
    public ServiceResponse createWithImages(
            String name,
            String description,
            String category,
            Double price,
            Boolean isActive,
            List<MultipartFile> images
    ) {

        if (serviceRepository.existsByName(name)) {
            throw new DuplicateResourceException("Service already exists");
        }

        // 1️⃣ First create service object
        Service service = Service.builder()
                .name(name)
                .description(description)
                .category(category)
                .price(price)
                .isActive(isActive)
                .build();

        // 2️⃣ Handle images safely
        if (images != null && !images.isEmpty()) {

            Set<ServiceImage> imageEntities = images.stream()
                    .map(file -> {
                        String url = cloudinaryService.uploadFile(file);

                        return ServiceImage.builder()
                                .imageUrl(url)
                                .service(service)   // now service exists ✔
                                .build();
                    })
                    .collect(Collectors.toSet());

            service.setImages(imageEntities);
        }

        // 3️⃣ Save service
        serviceRepository.save(service);

        return map(service);
    }

    /*
    =========================
    GET ALL SERVICES
    =========================
    */
    @Transactional(readOnly = true)
    public List<ServiceResponse> getAll() {
        return serviceRepository.findAll()
                .stream()
                .map(this::map)
                .toList();
    }

    /*
    =========================
    UPDATE WITHOUT IMAGES
    =========================
    */
    @Transactional
    public ServiceResponse update(Long id, ServiceRequest dto) {

        Service service = serviceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Service not found"));

        if (!service.getName().equals(dto.name())
                && serviceRepository.existsByName(dto.name())) {
            throw new DuplicateResourceException("Service already exists");
        }

        service.setName(dto.name());
        service.setDescription(dto.description());
        service.setPrice(dto.price());
        service.setIsActive(dto.isActive());
        service.setCategory(dto.category());

        return map(service);
    }

    /*
    =========================
    UPDATE WITH IMAGES
    =========================
    */
    @Transactional
    public ServiceResponse updateWithImages(
            Long id,
            String name,
            String description,
            String category,
            Double price,
            Boolean isActive,
            List<String> existingImageUrls,
            List<MultipartFile> images
    ) {

        Service service = serviceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Service not found"));

        // duplicate name protection
        if (!service.getName().equals(name)
                && serviceRepository.existsByName(name)) {
            throw new DuplicateResourceException("Service already exists");
        }

        service.setName(name);
        service.setDescription(description);
        service.setCategory(category);
        service.setPrice(price);
        service.setIsActive(isActive);

        /*
        ===== SAFE IMAGE UPDATE =====
        */

        List<String> safeExistingUrls =
                existingImageUrls != null ? existingImageUrls : new ArrayList<>();

// remove images not kept
        service.getImages().removeIf(img ->
                !safeExistingUrls.contains(img.getImageUrl())
        );

// upload new images
        if (images != null && !images.isEmpty()) {
            for (MultipartFile file : images) {

                String url = cloudinaryService.uploadFile(file);

                ServiceImage img = ServiceImage.builder()
                        .imageUrl(url)
                        .service(service)
                        .build();

                service.getImages().add(img);
            }
        }

        return map(service);
    }

    /*
=========================
GET SERVICE BY ID
=========================
*/
    @Transactional(readOnly = true)
    public ServiceResponse getById(Long id) {

        Service service = serviceRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Service not found with id: " + id)
                );

        return map(service);
    }

    /*
    =========================
    DELETE SERVICE
    =========================
    */
    @Transactional
    public void delete(Long id) {
        Service service = serviceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Service not found"));

        serviceRepository.delete(service);
    }

    /*
    =========================
    ENTITY → DTO MAPPING
    =========================
    */
    private ServiceResponse map(Service s) {
        List<String> urls = s.getImages()
                .stream()
                .map(ServiceImage::getImageUrl)
                .toList();

        return new ServiceResponse(
                s.getId(),
                s.getName(),
                s.getDescription(),
                s.getPrice(),
                s.getIsActive(),
                urls,
                s.getCategory(),
                null,
                null
        );
    }

    @Transactional(readOnly = true)
    public List<ServiceResponse> getNewServices() {
        return serviceRepository
                .findTop6ByOrderByCreatedAtDesc()
                .stream()
                .map(this::map)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ServiceResponse> getServices(String category) {

        List<Service> services;

        if (category != null && !category.isBlank()) {
            services = serviceRepository.findByCategoryIgnoreCase(category);
        } else {
            services = serviceRepository.findAll();
        }

        return services.stream()
                .map(this::map)
                .toList();
    }
}