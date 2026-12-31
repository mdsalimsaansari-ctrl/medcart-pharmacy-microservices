package com.medcart.auth.config;

import com.medcart.auth.model.User;
import com.medcart.auth.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataLoader implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        seedUserIfAbsent("Default Customer", "customer@medcart.com", "password123", "CUSTOMER");
        seedUserIfAbsent("System Administrator", "admin@medcart.com", "admin123", "ADMIN");
    }

    private void seedUserIfAbsent(String name, String email, String rawPassword, String role) {
        if (!userRepository.existsByEmailIgnoreCase(email)) {
            userRepository.save(User.builder()
                    .name(name)
                    .email(email.toLowerCase())
                    .password(passwordEncoder.encode(rawPassword))
                    .role(role)
                    .build());
            log.info("Seeded {} account '{}' with BCrypt password", role, email);
        }
    }
}
