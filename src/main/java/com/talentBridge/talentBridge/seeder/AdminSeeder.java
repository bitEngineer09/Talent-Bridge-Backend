package com.talentBridge.talentBridge.seeder;

import com.talentBridge.talentBridge.entity.User;
import com.talentBridge.talentBridge.model.Role;
import com.talentBridge.talentBridge.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AdminSeeder implements CommandLineRunner {
    // commandLineRunner -> runs once on application startup
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.findByEmail("admin@mail.com").isEmpty()) {
            User admin = User.builder()
                    .name("Super Admin")
                    .email("admin@mail.com")
                    .password(passwordEncoder.encode("admin@123"))
                    .role(Role.ADMIN)
                    .build();
            userRepository.save(admin);
        }
    }
}
