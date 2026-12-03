package com.uqu.eventportal.service;

import com.uqu.eventportal.dto.ReportResponse;
import com.uqu.eventportal.entity.AttendanceLog;
import com.uqu.eventportal.entity.Booking;
import com.uqu.eventportal.entity.BookingStatus;
import com.uqu.eventportal.entity.Role;
import com.uqu.eventportal.entity.User;
import com.uqu.eventportal.entity.Workshop;
import com.uqu.eventportal.exception.NotFoundException;
import com.uqu.eventportal.repository.AttendanceLogRepository;
import com.uqu.eventportal.repository.BookingRepository;
import com.uqu.eventportal.repository.WorkshopRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Owner: Mashael — F-08 unit tests for ReportService (numbers, CSV export, only own workshops).
 */
@ExtendWith(MockitoExtension.class)
class ReportServiceTest {

    @Mock
    private WorkshopRepository workshopRepository;

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private AttendanceLogRepository attendanceLogRepository;

    @Mock
    private CurrentUserService currentUser;

    @InjectMocks
    private ReportService reportService;

    private Workshop workshop;
    private User coordinator;

    /** Workshop 1 (30 seats) owned by coordinator 5, who is the logged-in user in most tests. */
    @BeforeEach
    void setUp() {
        coordinator = new User("Dr. Sarah", "coordinator@uqu.edu.sa", "hash", Role.COORDINATOR);
        ReflectionTestUtils.setField(coordinator, "id", 5L);

        workshop = new Workshop();
        workshop.setCoordinator(coordinator);
        ReflectionTestUtils.setField(workshop, "id", 1L);
        workshop.setTitle("UI/UX Design Basics");
        workshop.setMaxCapacity(30);
    }

    @Test
    void summary_countsBookings_andCalculatesAttendanceRate() {
        when(workshopRepository.findById(1L)).thenReturn(Optional.of(workshop));
        when(currentUser.get()).thenReturn(coordinator);
        when(bookingRepository.countByWorkshopIdAndBookingStatus(1L, BookingStatus.CONFIRMED)).thenReturn(6L);
        when(bookingRepository.countByWorkshopIdAndBookingStatus(1L, BookingStatus.WAITLISTED)).thenReturn(2L);
        when(attendanceLogRepository.countByBookingWorkshopId(1L)).thenReturn(5L);

        ReportResponse r = reportService.summary(1L);

        assertEquals(30, r.capacity());
        assertEquals(6, r.registered());
        assertEquals(2, r.waitlisted());
        assertEquals(5, r.attended());
        assertEquals(83.3, r.attendanceRate());   // 5 / 6 = 83.33% rounded to one decimal
    }

    @Test
    void summary_withNoRegistrations_rateIsZero() {
        when(workshopRepository.findById(1L)).thenReturn(Optional.of(workshop));
        when(currentUser.get()).thenReturn(coordinator);
        when(bookingRepository.countByWorkshopIdAndBookingStatus(1L, BookingStatus.CONFIRMED)).thenReturn(0L);
        when(bookingRepository.countByWorkshopIdAndBookingStatus(1L, BookingStatus.WAITLISTED)).thenReturn(0L);
        when(attendanceLogRepository.countByBookingWorkshopId(1L)).thenReturn(0L);

        ReportResponse r = reportService.summary(1L);

        assertEquals(0.0, r.attendanceRate());    // no division by zero
    }

    @Test
    void summary_unknownWorkshop_throwsNotFound() {
        when(workshopRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> reportService.summary(99L));
    }

    @Test
    void csv_hasHeader_andOneLinePerBooking() {
        Booking attended = booking(10L, "Durar Al-Hasani", "student@uqu.edu.sa");
        Booking absent = booking(11L, "Lana Qassem", "lana@uqu.edu.sa");

        AttendanceLog log = new AttendanceLog(attended, new User());
        log.setCheckinTime(LocalDateTime.of(2026, 12, 3, 10, 5));

        when(workshopRepository.findById(1L)).thenReturn(Optional.of(workshop));
        when(currentUser.get()).thenReturn(coordinator);
        when(bookingRepository.findByWorkshopId(1L)).thenReturn(List.of(attended, absent));
        when(attendanceLogRepository.findByBookingId(10L)).thenReturn(Optional.of(log));
        when(attendanceLogRepository.findByBookingId(11L)).thenReturn(Optional.empty());

        String[] lines = reportService.attendanceCsv(1L).split("\n");

        assertEquals(3, lines.length);                // header + 2 bookings
        assertEquals("Student Name,Email,Booking Status,Attended,Check-in Time", lines[0]);
        assertEquals("\"Durar Al-Hasani\",\"student@uqu.edu.sa\",CONFIRMED,Yes,2026-12-03 10:05", lines[1]);
        assertEquals("\"Lana Qassem\",\"lana@uqu.edu.sa\",CONFIRMED,No,", lines[2]);
    }

    @Test
    void csv_nameWithComma_staysInOneColumn() {
        Booking b = booking(12L, "Al-Sulami, Mashael", "m@uqu.edu.sa");

        when(workshopRepository.findById(1L)).thenReturn(Optional.of(workshop));
        when(currentUser.get()).thenReturn(coordinator);
        when(bookingRepository.findByWorkshopId(1L)).thenReturn(List.of(b));
        when(attendanceLogRepository.findByBookingId(12L)).thenReturn(Optional.empty());

        String line = reportService.attendanceCsv(1L).split("\n")[1];

        assertTrue(line.startsWith("\"Al-Sulami, Mashael\","));
    }

    @Test
    void csv_unknownWorkshop_throwsNotFound() {
        when(workshopRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> reportService.attendanceCsv(99L));
    }

    @Test
    void otherCoordinator_cannotSeeSummary_throwsAccessDenied() {
        User otherCoordinator = new User("Dr. Huda", "huda@uqu.edu.sa", "hash", Role.COORDINATOR);
        ReflectionTestUtils.setField(otherCoordinator, "id", 6L);
        when(workshopRepository.findById(1L)).thenReturn(Optional.of(workshop));
        when(currentUser.get()).thenReturn(otherCoordinator);

        assertThrows(AccessDeniedException.class, () -> reportService.summary(1L));
    }

    @Test
    void otherCoordinator_cannotExportCsv_throwsAccessDenied() {
        User otherCoordinator = new User("Dr. Huda", "huda@uqu.edu.sa", "hash", Role.COORDINATOR);
        ReflectionTestUtils.setField(otherCoordinator, "id", 6L);
        when(workshopRepository.findById(1L)).thenReturn(Optional.of(workshop));
        when(currentUser.get()).thenReturn(otherCoordinator);

        assertThrows(AccessDeniedException.class, () -> reportService.attendanceCsv(1L));
        verify(bookingRepository, never()).findByWorkshopId(any());
    }

    /** Helper: a CONFIRMED booking for workshop 1. */
    private Booking booking(Long id, String name, String email) {
        Booking b = new Booking();
        ReflectionTestUtils.setField(b, "id", id);
        b.setUser(new User(name, email, "hash", Role.STUDENT));
        b.setWorkshop(workshop);
        b.setBookingStatus(BookingStatus.CONFIRMED);
        return b;
    }
}
