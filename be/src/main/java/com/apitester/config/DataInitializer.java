package com.apitester.config;

import com.apitester.entity.User;
import com.apitester.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;

@Component
@Profile("dev")
@RequiredArgsConstructor
@Slf4j
public class DataInitializer {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @PostConstruct
    public void init() {
        if (!userRepository.existsByUsername("admin")) {
            User admin = User.builder()
                    .username("admin")
                    .passwordHash(passwordEncoder.encode("admin123"))
                    .email("admin@apitester.com")
                    .role("ADMIN")
                    .avatarUrl(null)
                    .build();
            userRepository.save(admin);
            log.info("Default admin user created (username: admin, password: admin123)");
        } else {
            log.info("Admin user already exists, skipping initialization");
        }
    }
}
