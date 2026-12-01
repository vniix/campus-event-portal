package com.uqu.eventportal.service;

import com.uqu.eventportal.entity.Booking;
import com.uqu.eventportal.entity.BookingStatus;
import com.uqu.eventportal.repository.BookingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/** Owner: Lana Qassem — F-07 Automated Waitlist Queue */
@Service
public class WaitlistService {

    private final BookingRepository bookingRepository;

    public WaitlistService(BookingRepository bookingRepository) {
        this.bookingRepository = bookingRepository;
    }

    // Called when a CONFIRMED booking is cancelled:
    // the first student in the waiting list gets the free seat
    @Transactional
    public void promoteNext(Long workshopId) {
        // find the first WAITLISTED booking (the one who joined the list earliest)
        Optional<Booking> next = bookingRepository
                .findFirstByWorkshopIdAndBookingStatusOrderByBookingTimeAsc(workshopId, BookingStatus.WAITLISTED);

        // if there is someone waiting, confirm her booking
        if (next.isPresent()) {
            Booking booking = next.get();
            booking.setBookingStatus(BookingStatus.CONFIRMED);
            bookingRepository.save(booking);
        }
    }
}