package com.uqu.eventportal.config;

import com.uqu.eventportal.entity.Role;
import com.uqu.eventportal.entity.User;
import com.uqu.eventportal.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Creates two demo accounts the first time the app runs, so everyone can log in from day 1.
 *   coordinator@uqu.edu.sa / Password123
 *   student@uqu.edu.sa     / Password123
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository users;
    private final PasswordEncoder encoder;

    public DataSeeder(UserRepository users, PasswordEncoder encoder) {
        this.users = users;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        if (!users.existsByEmail("coordinator@uqu.edu.sa")) {
            users.save(new User("Dr. Sarah", "coordinator@uqu.edu.sa", encoder.encode("Password123"), Role.COORDINATOR));
        }
        if (!users.existsByEmail("student@uqu.edu.sa")) {
            users.save(new User("Durar Al-Hasani", "student@uqu.edu.sa", encoder.encode("Password123"), Role.STUDENT));
        }
    }
}
