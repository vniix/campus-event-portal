package com.uqu.eventportal.dto;

import com.uqu.eventportal.entity.User;

/** Safe user data sent to the browser (never the password hash). */
public record UserResponse(Long id, String fullName, String email, String role) {
    public static UserResponse from(User u) {
        return new UserResponse(u.getId(), u.getFullName(), u.getEmail(), u.getRole().name());
    }
}
