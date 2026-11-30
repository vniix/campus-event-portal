package com.uqu.eventportal.dto;

import jakarta.validation.constraints.NotBlank;

/** Owner: Mashael — body of POST /api/check-in/verify (the text read from the QR). */
public record CheckInRequest(@NotBlank(message = "QR code is required") String qrCodeHash,
                             Long workshopId) {}
