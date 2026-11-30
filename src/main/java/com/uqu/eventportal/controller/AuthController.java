package com.uqu.eventportal.controller;

import com.uqu.eventportal.dto.RegisterRequest;
import com.uqu.eventportal.dto.UserResponse;
import com.uqu.eventportal.service.AuthService;
import com.uqu.eventportal.service.CurrentUserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/**
 * Owner: Lana Asim
 * POST /api/auth/login and /api/auth/logout are handled by Spring Security (see SecurityConfig).
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final CurrentUserService currentUser;

    public AuthController(AuthService authService, CurrentUserService currentUser) {
        this.authService = authService;
        this.currentUser = currentUser;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    /** Who is logged in? Used by the pages to show the name and the right menu. */
    @GetMapping("/me")
    public UserResponse me() {
        return UserResponse.from(currentUser.get());
    }
}
