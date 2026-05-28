package com.healthtrack.config;

import com.healthtrack.model.User;
import com.healthtrack.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository  userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository  = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userRepository.existsByEmail("admin@gmail.com")) return;

        User admin = new User();
        admin.setRole("Admin");
        admin.setNom("Admin");
        admin.setPrenom("Super");
        admin.setEmail("admin@gmail.com");
        admin.setMotDePasse(passwordEncoder.encode("admin123"));
        userRepository.save(admin);

        log.info("Compte admin créé : admin@gmail.com");
    }
}
