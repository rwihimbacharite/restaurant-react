package com.thereserve.restaurant.config;

import com.thereserve.restaurant.model.AppUser;
import com.thereserve.restaurant.model.DiningTable;
import com.thereserve.restaurant.repository.AppUserRepository;
import com.thereserve.restaurant.repository.DiningTableRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.nio.charset.StandardCharsets;

@Component
public class DataInitializer implements CommandLineRunner {
    private final DiningTableRepository tableRepository;
    private final AppUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final String adminEmail;
    private final String adminPassword;

    public DataInitializer(
            DiningTableRepository tableRepository,
            AppUserRepository userRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.admin.email}") String adminEmail,
            @Value("${app.admin.password}") String adminPassword
    ) {
        this.tableRepository = tableRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.adminEmail = adminEmail.trim().toLowerCase(Locale.ROOT);
        this.adminPassword = adminPassword;
    }

    @Override
    public void run(String... args) {
        if (adminPassword == null || adminPassword.isBlank()) {
            throw new IllegalStateException("Set APP_ADMIN_PASSWORD in backend/.env before starting the API.");
        }
        if (adminPassword.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalStateException("APP_ADMIN_PASSWORD must be at most 72 UTF-8 bytes for BCrypt.");
        }
        if (tableRepository.count() == 0) {
            tableRepository.saveAll(List.of(
                    new DiningTable("Table 1", 2),
                    new DiningTable("Table 2", 4),
                    new DiningTable("Table 3", 4),
                    new DiningTable("Table 4", 6),
                    new DiningTable("Table 5", 8)
            ));
        }
        AppUser admin = userRepository.findByEmailIgnoreCase(adminEmail).orElseGet(() ->
                new AppUser(
                        "Administrator",
                        adminEmail,
                        "",
                        passwordEncoder.encode(adminPassword),
                        "admin",
                        Instant.now()
                ));
        if (!admin.getRole().equals("admin")) {
            throw new IllegalStateException("APP_ADMIN_EMAIL already belongs to a non-administrator account.");
        }
        admin.setPasswordHash(passwordEncoder.encode(adminPassword));
        userRepository.save(admin);
    }
}
