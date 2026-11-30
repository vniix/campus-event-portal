package com.uqu.eventportal.service;

import com.uqu.eventportal.dto.CheckInRequest;
import com.uqu.eventportal.dto.CheckInResponse;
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
     * TODO (Mashael):
     * 1. findByQrCodeHash -> empty?          return NOT_FOUND "No Registration Found"
     * 2. workshopId given and different?     return WRONG_WORKSHOP
     * 3. status not CONFIRMED?               return NOT_CONFIRMED
     * 4. attendanceLogRepository.existsByBookingId? return ALREADY_CHECKED_IN
     * 5. save new AttendanceLog(booking, currentUser.get()) and return ADMITTED with student name
     */
    @Transactional
    public CheckInResponse verify(CheckInRequest request) {
        throw new UnsupportedOperationException("TODO");
    }
}
