package com.uqu.eventportal.service;

import com.uqu.eventportal.dto.CheckInRequest;
import com.uqu.eventportal.dto.CheckInResponse;
import com.uqu.eventportal.entity.AttendanceLog;
import com.uqu.eventportal.entity.Booking;
import com.uqu.eventportal.entity.BookingStatus;
import java.util.Optional;
import com.uqu.eventportal.repository.AttendanceLogRepository;
import com.uqu.eventportal.repository.BookingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Owner: Mashael — F-05 QR Gate Check-in */
@Service
public class CheckInService {

    private final BookingRepository bookingRepository;
    private final AttendanceLogRepository attendanceLogRepository;
    private final CurrentUserService currentUser;

    public CheckInService(BookingRepository bookingRepository, AttendanceLogRepository attendanceLogRepository,
                          CurrentUserService currentUser) {
        this.bookingRepository = bookingRepository;
        this.attendanceLogRepository = attendanceLogRepository;
        this.currentUser = currentUser;
    }

    /**
     * F-05: verifies a scanned QR ticket. Checks run in this order:
     * 1. findByQrCodeHash -> empty?          return NOT_FOUND "No Registration Found"
     * 2. workshopId given and different?     return WRONG_WORKSHOP
     * 3. status not CONFIRMED?               return NOT_CONFIRMED
     * 4. attendanceLogRepository.existsByBookingId? return ALREADY_CHECKED_IN
     * 5. save new AttendanceLog(booking, currentUser.get()) and return ADMITTED with student name
     */
    @Transactional
    public CheckInResponse verify(CheckInRequest request) {
        // 1) Is there a booking with this QR?
        Optional<Booking> found = bookingRepository.findByQrCodeHash(request.qrCodeHash().trim());
        if (found.isEmpty()) {
            return new CheckInResponse("NOT_FOUND", "No Registration Found", null, null);
        }
        Booking booking = found.get();
        String studentName = booking.getUser().getFullName();
        String workshopTitle = booking.getWorkshop().getTitle();

        // 2) Is the ticket for the workshop being scanned?
        if (request.workshopId() != null && !booking.getWorkshop().getId().equals(request.workshopId())) {
            return new CheckInResponse("WRONG_WORKSHOP", "This ticket is for another workshop",
                    studentName, workshopTitle);
        }

        // 3) Only confirmed bookings can enter (not waitlisted or cancelled)
        if (booking.getBookingStatus() != BookingStatus.CONFIRMED) {
            return new CheckInResponse("NOT_CONFIRMED", "Booking is " + booking.getBookingStatus(),
                    studentName, workshopTitle);
        }

        // 4) Was this ticket already scanned?
        if (attendanceLogRepository.existsByBookingId(booking.getId())) {
            return new CheckInResponse("ALREADY_CHECKED_IN", "Already checked in",
                    studentName, workshopTitle);
        }

        // 5) All good: save attendance and admit
        attendanceLogRepository.save(new AttendanceLog(booking, currentUser.get()));
        return new CheckInResponse("ADMITTED", "Welcome, " + studentName, studentName, workshopTitle);
    }
}