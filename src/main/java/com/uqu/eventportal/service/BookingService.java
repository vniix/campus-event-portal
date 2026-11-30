package com.uqu.eventportal.service;

import com.uqu.eventportal.dto.BookingResponse;
import com.uqu.eventportal.repository.BookingRepository;
import com.uqu.eventportal.repository.WorkshopRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Owner: Layal — F-04 Booking & QR Ticket (+ cancel) */
@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final WorkshopRepository workshopRepository;
    private final WaitlistService waitlistService;
    private final CurrentUserService currentUser;

    public BookingService(BookingRepository bookingRepository, WorkshopRepository workshopRepository,
                          WaitlistService waitlistService, CurrentUserService currentUser) {
        this.bookingRepository = bookingRepository;
        this.workshopRepository = workshopRepository;
        this.waitlistService = waitlistService;
        this.currentUser = currentUser;
    }

    /**
     * TODO (Layal):
     * 1. workshop must exist and be PUBLISHED (NotFoundException)
     * 2. student must not already have an active booking:
     *    existsByUserIdAndWorkshopIdAndBookingStatusNot(userId, workshopId, CANCELLED) -> BusinessRuleException("Already booked")
     * 3. confirmed = countByWorkshopIdAndBookingStatus(workshopId, CONFIRMED)
     *    if confirmed < maxCapacity -> CONFIRMED, else -> WAITLISTED
     * 4. qrCodeHash = random unique value (UUID + SHA-256) — no personal data inside
     * 5. save and return BookingResponse.from(booking)
     */
    @Transactional
    public BookingResponse book(Long workshopId) {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * TODO (Layal):
     * 1. booking must belong to the logged-in student (else BusinessRuleException / 403)
     * 2. set status CANCELLED
     * 3. if it was CONFIRMED -> waitlistService.promoteNext(workshopId)
     */
    @Transactional
    public void cancel(Long bookingId) {
        throw new UnsupportedOperationException("TODO");
    }

    /** Owner: Durar (F-06 dashboard) — all bookings of the logged-in student, newest first. */
    public List<BookingResponse> myBookings() {
        throw new UnsupportedOperationException("TODO");
    }

    /** TODO (Layal): one booking of the logged-in student (for the ticket page). */
    public BookingResponse getMyBooking(Long bookingId) {
        throw new UnsupportedOperationException("TODO");
    }
}
