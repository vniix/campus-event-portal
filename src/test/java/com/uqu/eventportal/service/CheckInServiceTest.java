package com.uqu.eventportal.service;

import com.uqu.eventportal.dto.CheckInRequest;
import com.uqu.eventportal.dto.CheckInResponse;
import com.uqu.eventportal.entity.AttendanceLog;
import com.uqu.eventportal.entity.Booking;
import com.uqu.eventportal.entity.BookingStatus;
import com.uqu.eventportal.entity.Role;
import com.uqu.eventportal.entity.User;
import com.uqu.eventportal.entity.Workshop;
import com.uqu.eventportal.repository.AttendanceLogRepository;
import com.uqu.eventportal.repository.BookingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Owner: Mashael — F-05 unit tests for CheckInService.verify.
 * One test for each of the five results + one for trimming the scanned text.
 */
@ExtendWith(MockitoExtension.class)
class CheckInServiceTest {

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private AttendanceLogRepository attendanceLogRepository;

    @Mock
    private CurrentUserService currentUser;

    @InjectMocks
    private CheckInService checkInService;

    private Booking booking;
    private User coordinator;

    /** A confirmed booking (id 10) for workshop 1, QR text "valid-hash". */
    @BeforeEach
    void setUp() {
        User student = new User("Durar Al-Hasani", "student@uqu.edu.sa", "hash", Role.STUDENT);
        coordinator = new User("Dr. Sarah", "coordinator@uqu.edu.sa", "hash", Role.COORDINATOR);

        Workshop workshop = new Workshop();
        ReflectionTestUtils.setField(workshop, "id", 1L);
        workshop.setTitle("UI/UX Design Basics");

        booking = new Booking();
        ReflectionTestUtils.setField(booking, "id", 10L);
        booking.setUser(student);
        booking.setWorkshop(workshop);
        booking.setQrCodeHash("valid-hash");
        booking.setBookingStatus(BookingStatus.CONFIRMED);
    }

    @Test
    void validTicket_isAdmitted_andAttendanceIsSaved() {
        when(bookingRepository.findByQrCodeHash("valid-hash")).thenReturn(Optional.of(booking));
        when(attendanceLogRepository.existsByBookingId(10L)).thenReturn(false);
        when(currentUser.get()).thenReturn(coordinator);

        CheckInResponse res = checkInService.verify(new CheckInRequest("valid-hash", 1L));

        assertEquals("ADMITTED", res.result());
        assertEquals("Durar Al-Hasani", res.studentName());
        assertEquals("UI/UX Design Basics", res.workshopTitle());

        // the attendance log is saved with the right booking and the coordinator who scanned
        ArgumentCaptor<AttendanceLog> saved = ArgumentCaptor.forClass(AttendanceLog.class);
        verify(attendanceLogRepository).save(saved.capture());
        assertSame(booking, saved.getValue().getBooking());
        assertSame(coordinator, saved.getValue().getScannedBy());
    }

    @Test
    void unknownQr_returnsNotFound_andSavesNothing() {
        when(bookingRepository.findByQrCodeHash("abc123")).thenReturn(Optional.empty());

        CheckInResponse res = checkInService.verify(new CheckInRequest("abc123", 1L));

        assertEquals("NOT_FOUND", res.result());
        assertEquals("No Registration Found", res.message());
        assertNull(res.studentName());
        verify(attendanceLogRepository, never()).save(any());
    }

    @Test
    void secondScan_returnsAlreadyCheckedIn_andSavesNothing() {
        when(bookingRepository.findByQrCodeHash("valid-hash")).thenReturn(Optional.of(booking));
        when(attendanceLogRepository.existsByBookingId(10L)).thenReturn(true);

        CheckInResponse res = checkInService.verify(new CheckInRequest("valid-hash", 1L));

        assertEquals("ALREADY_CHECKED_IN", res.result());
        verify(attendanceLogRepository, never()).save(any());
    }

    @Test
    void ticketForAnotherWorkshop_returnsWrongWorkshop() {
        when(bookingRepository.findByQrCodeHash("valid-hash")).thenReturn(Optional.of(booking));

        // the coordinator is scanning for workshop 2, but the ticket is for workshop 1
        CheckInResponse res = checkInService.verify(new CheckInRequest("valid-hash", 2L));

        assertEquals("WRONG_WORKSHOP", res.result());
        verify(attendanceLogRepository, never()).save(any());
    }

    @Test
    void waitlistedBooking_returnsNotConfirmed() {
        booking.setBookingStatus(BookingStatus.WAITLISTED);
        when(bookingRepository.findByQrCodeHash("valid-hash")).thenReturn(Optional.of(booking));

        CheckInResponse res = checkInService.verify(new CheckInRequest("valid-hash", 1L));

        assertEquals("NOT_CONFIRMED", res.result());
        verify(attendanceLogRepository, never()).save(any());
    }

    @Test
    void scannedTextWithSpaces_isTrimmed() {
        when(bookingRepository.findByQrCodeHash("valid-hash")).thenReturn(Optional.of(booking));
        when(attendanceLogRepository.existsByBookingId(10L)).thenReturn(false);
        when(currentUser.get()).thenReturn(coordinator);

        CheckInResponse res = checkInService.verify(new CheckInRequest("  valid-hash  ", 1L));

        assertEquals("ADMITTED", res.result());
    }
}
