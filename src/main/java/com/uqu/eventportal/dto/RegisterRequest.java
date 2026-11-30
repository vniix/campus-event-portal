package com.uqu.eventportal.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Owner: Lana Asim — body of POST /api/auth/register (students register themselves). */
public record RegisterRequest(
        @NotBlank(message = "Name is required") @Size(max = 100) String fullName,
        @NotBlank @Email(message = "Invalid email") String email,
        @NotBlank @Size(min = 8, message = "Password must be at least 8 characters") String password
) {}
