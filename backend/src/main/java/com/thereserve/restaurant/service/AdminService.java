package com.thereserve.restaurant.service;

import com.thereserve.restaurant.model.AppUser;
import com.thereserve.restaurant.repository.AppUserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class AdminService {
    private final AppUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final String adminEmail;

    public AdminService(
            AppUserRepository userRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.admin.email}") String adminEmail
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.adminEmail = adminEmail.trim().toLowerCase(Locale.ROOT);
    }

    @Transactional(readOnly = true)
    public void authorize(String password) {
        AppUser admin = userRepository.findByEmailIgnoreCase(adminEmail)
                .filter(user -> user.getRole().equals("admin"))
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Unauthorized"));
        if (password == null || !passwordEncoder.matches(password, admin.getPasswordHash())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Unauthorized");
        }
    }
}
