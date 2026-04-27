package com.talentBridge.talentBridge.repository;

import com.talentBridge.talentBridge.entity.ServiceImage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ServiceImageRepository
        extends JpaRepository<ServiceImage, Long> {

    List<ServiceImage> findByServiceId(Long serviceId);
}
