package com.talentBridge.talentBridge.services;

import com.talentBridge.talentBridge.dto.*;
import com.talentBridge.talentBridge.entity.Technician;
import com.talentBridge.talentBridge.entity.User;
import com.talentBridge.talentBridge.exception.*;
import com.talentBridge.talentBridge.model.Role;
import com.talentBridge.talentBridge.repository.TechnicianRepository;
import com.talentBridge.talentBridge.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TechnicianService {

    private final TechnicianRepository repo;
    private final UserRepository userRepo;
    private final PasswordEncoder passwordEncoder;

    // CREATE
    public TechnicianResponse create(TechnicianRequest dto) {

        // 🔥 phone अब users table में है
        if (userRepo.existsByPhone(dto.phone()))
            throw new DuplicateResourceException("Phone already exists");

        if (userRepo.existsByEmail(dto.email()))
            throw new DuplicateResourceException("Email already exists");

        // Step 1: Create User
        User user = User.builder()
                .name(dto.name())
                .email(dto.email())
                .phone(dto.phone())
                .password(passwordEncoder.encode(dto.password()))
                .role(Role.TECHNICIAN)
                .build();

        userRepo.save(user);

        // Step 2: Create Technician
        Technician tech = new Technician();
        tech.setSpecialization(dto.specialization());
        tech.setIsAvailable(dto.isAvailable());
        tech.setUser(user);

        repo.save(tech);

        return map(tech);
    }

    // GET ALL
    public List<TechnicianResponse> getAll() {
        return repo.findAll().stream().map(this::map).toList();
    }

    // UPDATE
    public TechnicianResponse update(Long id, TechnicianRequest dto) {

        Technician tech = repo.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Technician not found"));

        tech.setSpecialization(dto.specialization());
        tech.setIsAvailable(dto.isAvailable());

        // update user instead
        User user = tech.getUser();
        user.setName(dto.name());
        user.setEmail(dto.email());
        user.setPhone(dto.phone());

        userRepo.save(user);
        repo.save(tech);

        return map(tech);
    }

    // DELETE
    public void delete(Long id) {

        Technician tech = repo.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Technician not found"));

        // optionally delete user also
        User user = tech.getUser();

        repo.delete(tech);
        userRepo.delete(user);
    }

    // MAP
    private TechnicianResponse map(Technician t) {

        User user = t.getUser();

        return new TechnicianResponse(
                t.getId(),
                user.getName(),
                user.getPhone(),
                t.getSpecialization(),
                t.getIsAvailable()
        );
    }
}