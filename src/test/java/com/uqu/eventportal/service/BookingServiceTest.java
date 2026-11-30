package com.uqu.eventportal.service;

import com.uqu.eventportal.dto.BookingResponse;
import com.uqu.eventportal.entity.Booking;
import com.uqu.eventportal.entity.BookingStatus;
import com.uqu.eventportal.entity.User;
import com.uqu.eventportal.entity.Workshop;
import com.uqu.eventportal.entity.WorkshopStatus;
import com.uqu.eventportal.exception.BusinessRuleException;
import com.uqu.eventportal.repository.BookingRepository;
import com.uqu.eventportal.repository.WorkshopRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private WorkshopRepository workshopRepository;

    @Mock
    private WaitlistService waitlistService;

    @Mock
    private CurrentUserService currentUser;

    @InjectMocks
    private BookingService bookingService;

    @Test
    void bookWithFreeSeatsShouldBeConfirmed() {
        User user = mock(User.class);
        when(user.getId()).thenReturn(1L);

        Workshop workshop = mock(Workshop.class);
        when(workshop.getStatus()).thenReturn(WorkshopStatus.PUBLISHED);
        when(workshop.getMaxCapacity()).thenReturn(10);

        when(workshopRepository.findById(1L)).thenReturn(Optional.of(workshop));
        when(currentUser.get()).thenReturn(user);
        when(bookingRepository.existsByUserIdAndWorkshopIdAndBookingStatusNot(
                1L, 1L, BookingStatus.CANCELLED)).thenReturn(false);
        when(bookingRepository.countByWorkshopIdAndBookingStatus(
                1L, BookingStatus.CONFIRMED)).thenReturn(5L);

        when(bookingRepository.save(any(Booking.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        BookingResponse response = bookingService.book(1L);

        assertEquals("CONFIRMED", response.status());
        assertNotNull(response.qrCodeHash());
        assertFalse(response.qrCodeHash().isBlank());
    }

    @Test
    void bookWhenWorkshopIsFullShouldBeWaitlisted() {
        User user = mock(User.class);
        when(user.getId()).thenReturn(1L);

        Workshop workshop = mock(Workshop.class);
        when(workshop.getStatus()).thenReturn(WorkshopStatus.PUBLISHED);
        when(workshop.getMaxCapacity()).thenReturn(10);

        when(workshopRepository.findById(1L)).thenReturn(Optional.of(workshop));
        when(currentUser.get()).thenReturn(user);
        when(bookingRepository.existsByUserIdAndWorkshopIdAndBookingStatusNot(
                1L, 1L, BookingStatus.CANCELLED)).thenReturn(false);
        when(bookingRepository.countByWorkshopIdAndBookingStatus(
                1L, BookingStatus.CONFIRMED)).thenReturn(10L);

        when(bookingRepository.save(any(Booking.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        BookingResponse response = bookingService.book(1L);

        assertEquals("WAITLISTED", response.status());
        assertNotNull(response.qrCodeHash());
    }

    @Test
    void duplicateBookingShouldThrowException() {
        User user = mock(User.class);
        when(user.getId()).thenReturn(1L);

        Workshop workshop = mock(Workshop.class);
        when(workshop.getStatus()).thenReturn(WorkshopStatus.PUBLISHED);

        when(workshopRepository.findById(1L)).thenReturn(Optional.of(workshop));
        when(currentUser.get()).thenReturn(user);
        when(bookingRepository.existsByUserIdAndWorkshopIdAndBookingStatusNot(
                1L, 1L, BookingStatus.CANCELLED)).thenReturn(true);

        assertThrows(BusinessRuleException.class,
                () -> bookingService.book(1L));

        verify(bookingRepository, never()).save(any(Booking.class));
    }
}