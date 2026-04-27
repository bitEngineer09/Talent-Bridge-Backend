package com.talentBridge.talentBridge.repository;

import com.talentBridge.talentBridge.entity.Service;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ServiceRepository extends JpaRepository<Service, Long> {
    boolean existsByName(String name);

    List<Service> findByCategory(String category);

    List<Service> findTop6ByOrderByCreatedAtDesc();

    List<Service> findByCategoryIgnoreCase(String category);
}
