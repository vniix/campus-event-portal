package com.uqu.eventportal.service;

import com.uqu.eventportal.entity.User;
import com.uqu.eventportal.exception.NotFoundException;
import com.uqu.eventportal.repository.UserRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

/** Shared helper: returns the logged-in user. Use it in any service: currentUser.get() */
@Service
public class CurrentUserService {

    private final UserRepository userRepository;

    public CurrentUserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User get() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email).orElseThrow(() -> new NotFoundException("User not found"));
    }
}
