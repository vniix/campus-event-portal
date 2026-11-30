package com.uqu.eventportal.service;

import com.uqu.eventportal.dto.RegisterRequest;
import com.uqu.eventportal.dto.UserResponse;
import com.uqu.eventportal.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/** Owner: Lana Asim — F-01 User Authentication & Roles */
@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * TODO (Lana Asim):
     * 1. if email already exists -> throw new BusinessRuleException("Email already registered")
     * 2. hash the password with passwordEncoder.encode(...)
     * 3. save a new User with Role.STUDENT (coordinators are created by admin / DataSeeder)
     * 4. return UserResponse.from(savedUser)
     */
    public UserResponse register(RegisterRequest request) {
        throw new UnsupportedOperationException("TODO");
    }
}
