package com.talentBridge.talentBridge.repository;

import com.talentBridge.talentBridge.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    // custom query
    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);
    boolean existsByPhone(String phone);
}

// Note -> By extending UserRepository hume Automatic CRUD mil jata hai:
// 1. save()
// 2. findById()
// 3. delete()
// 4. findAll()
