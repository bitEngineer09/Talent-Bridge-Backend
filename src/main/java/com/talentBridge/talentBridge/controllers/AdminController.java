package com.talentBridge.talentBridge.controllers;

import com.talentBridge.talentBridge.entity.User;
import com.talentBridge.talentBridge.model.Role;
import com.talentBridge.talentBridge.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    @Autowired
    private UserRepository userRepository;

    // admin api check
    @GetMapping("/admin-dashboard")
    public String adminDashboard() {
        return "Admin access granted";
    }

    // admin create
    @PostMapping("/make-admin/{userId}")
    public ResponseEntity<?> makeAdmin(@PathVariable Long userId) {
        try {
            User user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));
            user.setRole(Role.ADMIN);
            userRepository.save(user);
            return ResponseEntity.ok("User promoted to ADMIN");

        } catch (RuntimeException e) {
            e.printStackTrace();
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Failed to update role");
        }
    }
}
