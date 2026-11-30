package com.uqu.eventportal.dto;

import com.uqu.eventportal.entity.Booking;
import java.time.LocalDateTime;

/** Owner: Layal — booking/ticket data sent to the student. */
public record BookingResponse(Long bookingId, Long workshopId, String workshopTitle, String location,
                              LocalDateTime startTime, String status, String qrCodeHash, LocalDateTime bookingTime) {
    public static BookingResponse from(Booking b) {
        return new BookingResponse(b.getId(), b.getWorkshop().getId(), b.getWorkshop().getTitle(),
                b.getWorkshop().getLocation(), b.getWorkshop().getStartTime(), b.getBookingStatus().name(),
                b.getQrCodeHash(), b.getBookingTime());
    }
}
