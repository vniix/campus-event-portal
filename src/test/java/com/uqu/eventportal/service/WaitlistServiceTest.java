package com.uqu.eventportal.service;

import com.uqu.eventportal.entity.Booking;
import com.uqu.eventportal.entity.BookingStatus;
import com.uqu.eventportal.repository.BookingRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WaitlistServiceTest {

    @Mock
    private BookingRepository bookingRepository;

    @InjectMocks
    private WaitlistService waitlistService;

    @Test
    void promoteNextShouldConfirmFirstWaitlistedBooking() {
        Booking waiting = mock(Booking.class);
        when(bookingRepository.findFirstByWorkshopIdAndBookingStatusOrderByBookingTimeAsc(
                1L, BookingStatus.WAITLISTED)).thenReturn(Optional.of(waiting));

        waitlistService.promoteNext(1L);

        verify(waiting).setBookingStatus(BookingStatus.CONFIRMED);
        verify(bookingRepository).save(waiting);
    }

    @Test
    void promoteNextWithEmptyWaitlistShouldDoNothing() {
        when(bookingRepository.findFirstByWorkshopIdAndBookingStatusOrderByBookingTimeAsc(
                1L, BookingStatus.WAITLISTED)).thenReturn(Optional.empty());

        waitlistService.promoteNext(1L);

        verify(bookingRepository, never()).save(any(Booking.class));
    }
}