package com.uqu.eventportal.service;

import com.uqu.eventportal.dto.RegisterRequest;
import com.uqu.eventportal.dto.UserResponse;
import com.uqu.eventportal.entity.Role;
import com.uqu.eventportal.entity.User;
import com.uqu.eventportal.exception.BusinessRuleException;
import com.uqu.eventportal.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Owner: Lana Asim — self-registration, validation errors, and current user profile. */
@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final CurrentUserService currentUserService;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            CurrentUserService currentUserService
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.currentUserService = currentUserService;
    }

    @Transactional
    public UserResponse register(RegisterRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Registration request is required");
        }

        String fullName = request.fullName() == null ? "" : request.fullName().trim();
        String normalizedEmail = request.email() == null ? "" : request.email().trim().toLowerCase();
        String rawPassword = request.password() == null ? "" : request.password();

        if (fullName.isEmpty()) {
            throw new BusinessRuleException("Full name is required");
        }
        if (normalizedEmail.isEmpty()) {
            throw new BusinessRuleException("Email is required");
        }
        if (rawPassword.length() < 8) {
            throw new BusinessRuleException("Password must be at least 8 characters");
        }
        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new BusinessRuleException("Email is already registered");
        }

        User user = new User(
                fullName,
                normalizedEmail,
                passwordEncoder.encode(rawPassword),
                Role.STUDENT
        );

        User saved = userRepository.save(user);
        return UserResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public UserResponse getCurrentUser() {
        return UserResponse.from(currentUserService.get());
    }
}