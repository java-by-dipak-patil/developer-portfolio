package com.portfolio.portfolio_api.security;

import com.portfolio.portfolio_api.entity.AppUser;
import com.portfolio.portfolio_api.entity.Role;
import com.portfolio.portfolio_api.repository.AppUserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Creates the admin account on startup from ADMIN_USERNAME / ADMIN_PASSWORD,
 * so no credentials live in code or migrations. Does nothing if the account already exists,
 * so changing ADMIN_PASSWORD later does NOT change an existing account's password.
 */
@Component
public class AdminUserInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminUserInitializer.class);
    private static final int MIN_PASSWORD_LENGTH = 12;

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final String username;
    private final String password;

    public AdminUserInitializer(
            AppUserRepository appUserRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.admin.username}") String username,
            @Value("${app.admin.password}") String password) {
        this.appUserRepository = appUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.username = username;
        this.password = password;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (username.isBlank() || password.isBlank()) {
            log.warn("ADMIN_USERNAME / ADMIN_PASSWORD not set: no admin account created. "
                    + "Write endpoints will be unusable until an admin exists.");
            return;
        }
        if (appUserRepository.existsByUsernameIgnoreCase(username)) {
            return;
        }
        if (password.length() < MIN_PASSWORD_LENGTH) {
            throw new IllegalStateException(
                    "ADMIN_PASSWORD must be at least " + MIN_PASSWORD_LENGTH + " characters");
        }

        AppUser admin = new AppUser();
        admin.setUsername(username);
        admin.setPasswordHash(passwordEncoder.encode(password));
        admin.setRole(Role.ADMIN);
        appUserRepository.save(admin);
        log.info("Created admin account '{}'", username);
    }
}
