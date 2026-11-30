package com.uqu.eventportal.service;

import com.uqu.eventportal.repository.BookingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Owner: Lana Qassem — F-07 Automated Waitlist Queue */
@Service
public class WaitlistService {

    private final BookingRepository bookingRepository;

    public WaitlistService(BookingRepository bookingRepository) {
        this.bookingRepository = bookingRepository;
    }

    /**
     * TODO (Lana Qassem): called when a CONFIRMED booking is cancelled.
     * findFirstByWorkshopIdAndBookingStatusOrderByBookingTimeAsc(workshopId, WAITLISTED)
     * -> if present, set it to CONFIRMED and save.
     */
    @Transactional
    public void promoteNext(Long workshopId) {
        throw new UnsupportedOperationException("TODO");
    }
}
