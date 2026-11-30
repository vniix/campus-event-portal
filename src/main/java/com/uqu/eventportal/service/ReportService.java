package com.uqu.eventportal.service;

import com.uqu.eventportal.dto.ReportResponse;
import com.uqu.eventportal.repository.AttendanceLogRepository;
import com.uqu.eventportal.repository.BookingRepository;
import com.uqu.eventportal.repository.WorkshopRepository;
import org.springframework.stereotype.Service;

/** Owner: Mashael — F-08 Attendance Analytics & CSV export */
@Service
public class ReportService {

    private final WorkshopRepository workshopRepository;
    private final BookingRepository bookingRepository;
    private final AttendanceLogRepository attendanceLogRepository;

    public ReportService(WorkshopRepository workshopRepository, BookingRepository bookingRepository,
                         AttendanceLogRepository attendanceLogRepository) {
        this.workshopRepository = workshopRepository;
        this.bookingRepository = bookingRepository;
        this.attendanceLogRepository = attendanceLogRepository;
    }

    /** TODO (Mashael): registered (CONFIRMED), waitlisted, attended, rate = attended / registered * 100 */
    public ReportResponse summary(Long workshopId) {
        throw new UnsupportedOperationException("TODO");
    }

    /** TODO (Mashael): CSV text: header "Student Name,Email,Booking Status,Attended,Check-in Time" + one line per booking. */
    public String attendanceCsv(Long workshopId) {
        throw new UnsupportedOperationException("TODO");
    }
}
