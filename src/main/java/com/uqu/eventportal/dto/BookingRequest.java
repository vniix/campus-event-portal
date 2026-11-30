package com.uqu.eventportal.dto;

import jakarta.validation.constraints.NotNull;

/** Owner: Layal — body of POST /api/bookings. */
public record BookingRequest(@NotNull(message = "workshopId is required") Long workshopId) {}
