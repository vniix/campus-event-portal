package com.uqu.eventportal.service;

import com.uqu.eventportal.dto.ReportResponse;
import com.uqu.eventportal.entity.AttendanceLog;
import com.uqu.eventportal.entity.Booking;
import com.uqu.eventportal.entity.BookingStatus;
import com.uqu.eventportal.entity.Workshop;
import com.uqu.eventportal.exception.NotFoundException;
import com.uqu.eventportal.repository.AttendanceLogRepository;
import com.uqu.eventportal.repository.BookingRepository;
import com.uqu.eventportal.repository.WorkshopRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.Optional;

/** Owner: Mashael — F-08 Attendance Analytics & CSV export */
@Service
public class ReportService {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final WorkshopRepository workshopRepository;
    private final BookingRepository bookingRepository;
    private final AttendanceLogRepository attendanceLogRepository;
    private final CurrentUserService currentUser;

    public ReportService(WorkshopRepository workshopRepository, BookingRepository bookingRepository,
                         AttendanceLogRepository attendanceLogRepository, CurrentUserService currentUser) {
        this.workshopRepository = workshopRepository;
        this.bookingRepository = bookingRepository;
        this.attendanceLogRepository = attendanceLogRepository;
        this.currentUser = currentUser;
    }

    /** F-08: attendance numbers for one workshop. */
    @Transactional(readOnly = true)
    public ReportResponse summary(Long workshopId) {
        Workshop workshop = ownWorkshop(workshopId);

        long registered = bookingRepository.countByWorkshopIdAndBookingStatus(workshopId, BookingStatus.CONFIRMED);
        long waitlisted = bookingRepository.countByWorkshopIdAndBookingStatus(workshopId, BookingStatus.WAITLISTED);
        long attended = attendanceLogRepository.countByBookingWorkshopId(workshopId);

        // Avoid dividing by zero; round to one decimal (e.g. 83.3)
        double rate = registered == 0 ? 0 : Math.round(attended * 1000.0 / registered) / 10.0;

        return new ReportResponse(workshop.getId(), workshop.getTitle(), workshop.getMaxCapacity(),
                registered, waitlisted, attended, rate);
    }

    /** F-08: CSV with one line per booking of the workshop. */
    @Transactional(readOnly = true)
    public String attendanceCsv(Long workshopId) {
        ownWorkshop(workshopId);

        StringBuilder csv = new StringBuilder();
        csv.append("Student Name,Email,Booking Status,Attended,Check-in Time\n");

        for (Booking booking : bookingRepository.findByWorkshopId(workshopId)) {
            Optional<AttendanceLog> log = attendanceLogRepository.findByBookingId(booking.getId());
            csv.append(cell(booking.getUser().getFullName())).append(',')
                    .append(cell(booking.getUser().getEmail())).append(',')
                    .append(booking.getBookingStatus()).append(',')
                    .append(log.isPresent() ? "Yes" : "No").append(',')
                    .append(log.map(l -> l.getCheckinTime().format(TIME)).orElse(""))
                    .append('\n');
        }
        return csv.toString();
    }

    /** Loads the workshop and makes sure it belongs to the logged-in coordinator (privacy). */
    private Workshop ownWorkshop(Long workshopId) {
        Workshop workshop = workshopRepository.findById(workshopId)
                .orElseThrow(() -> new NotFoundException("Workshop not found"));
        if (!workshop.getCoordinator().getId().equals(currentUser.get().getId())) {
            throw new AccessDeniedException("You can only view reports of your own workshops");
        }
        return workshop;
    }

    /** Wraps a value in quotes so commas or quotes inside a name do not break the CSV. */
    private String cell(String value) {
        if (value == null) return "";
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}