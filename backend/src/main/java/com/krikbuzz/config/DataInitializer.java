package com.krikbuzz.config;

import com.krikbuzz.entity.CricketMatch;
import com.krikbuzz.entity.FanUser;
import com.krikbuzz.entity.Role;
import com.krikbuzz.repository.MatchRepository;
import com.krikbuzz.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {
    private final MatchRepository matches;
    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final String adminEmail;
    private final String adminPassword;

    public DataInitializer(MatchRepository matches, UserRepository users, PasswordEncoder passwordEncoder,
                           @Value("${app.admin.email}") String adminEmail,
                           @Value("${app.admin.password}") String adminPassword) {
        this.matches = matches;
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.adminEmail = adminEmail;
        this.adminPassword = adminPassword;
    }

    @Override
    public void run(String... args) {
        matches.findById("demo").orElseGet(() -> matches.save(
            new CricketMatch("demo", "India", "Australia")));
        if (!adminEmail.isBlank() && !adminPassword.isBlank() && !users.existsByEmail(adminEmail.toLowerCase())) {
            if (adminPassword.length() < 8 || adminPassword.length() > 72) {
                throw new IllegalStateException("ADMIN_PASSWORD must contain between 8 and 72 characters");
            }
            users.save(new FanUser("Krikbuzz Admin", adminEmail.trim().toLowerCase(),
                passwordEncoder.encode(adminPassword), Role.ADMIN));
        }
    }
}
