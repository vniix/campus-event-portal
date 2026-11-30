package com.uqu.eventportal.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

/** Owner: Lana Qassem — body of POST/PUT /api/workshops. */
public record WorkshopRequest(
        @NotBlank(message = "Title is required") @Size(max = 150) String title,
        @Size(max = 2000) String description,
        @Size(max = 100) String department,
        @NotBlank(message = "Location is required") String location,
        @NotNull @Future(message = "Start time must be in the future") LocalDateTime startTime,
        @NotNull LocalDateTime endTime,
        @Min(value = 1, message = "Capacity must be at least 1") @Max(500) int maxCapacity
) {}
