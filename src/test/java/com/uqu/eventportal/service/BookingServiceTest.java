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
import com.uqu.eventportal.exception.NotFoundException;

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
    @Test
    void cancelConfirmedBookingShouldSetCancelledAndPromoteWaitlist() {
        User user = mock(User.class);
        when(user.getId()).thenReturn(1L);

        Workshop workshop = mock(Workshop.class);
        when(workshop.getId()).thenReturn(1L);

        Booking booking = mock(Booking.class);
        when(bookingRepository.findById(1L)).thenReturn(Optional.of(booking));
        when(currentUser.get()).thenReturn(user);
        when(booking.getUser()).thenReturn(user);
        when(booking.getBookingStatus()).thenReturn(BookingStatus.CONFIRMED);
        when(booking.getWorkshop()).thenReturn(workshop);

        bookingService.cancel(1L);

        verify(booking).setBookingStatus(BookingStatus.CANCELLED);
        verify(bookingRepository).save(booking);
        verify(waitlistService).promoteNext(1L);
    }
    @Test
    void bookUnpublishedWorkshopShouldThrowException() {
        Workshop workshop = mock(Workshop.class);
        when(workshopRepository.findById(1L)).thenReturn(Optional.of(workshop));
        when(workshop.getStatus()).thenReturn(WorkshopStatus.DRAFT);

        assertThrows(BusinessRuleException.class,
                () -> bookingService.book(1L));

        verify(bookingRepository, never()).save(any(Booking.class));
    }

    @Test
    void bookMissingWorkshopShouldThrowException() {
        when(workshopRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class,
                () -> bookingService.book(1L));
    }

    @Test
    void cancelAnotherUsersBookingShouldThrowException() {
        User owner = mock(User.class);
        User current = mock(User.class);
        when(owner.getId()).thenReturn(2L);
        when(current.getId()).thenReturn(1L);

        Booking booking = mock(Booking.class);
        when(bookingRepository.findById(1L)).thenReturn(Optional.of(booking));
        when(currentUser.get()).thenReturn(current);
        when(booking.getUser()).thenReturn(owner);

        assertThrows(BusinessRuleException.class,
                () -> bookingService.cancel(1L));

        verify(bookingRepository, never()).save(booking);
        verify(waitlistService, never()).promoteNext(1L);
    }

    @Test
    void cancelAlreadyCancelledBookingShouldThrowException() {
        User user = mock(User.class);
        when(user.getId()).thenReturn(1L);

        Booking booking = mock(Booking.class);
        when(bookingRepository.findById(1L)).thenReturn(Optional.of(booking));
        when(currentUser.get()).thenReturn(user);
        when(booking.getUser()).thenReturn(user);
        when(booking.getBookingStatus()).thenReturn(BookingStatus.CANCELLED);

        assertThrows(BusinessRuleException.class,
                () -> bookingService.cancel(1L));

        verify(bookingRepository, never()).save(booking);
    }

    @Test
    void cancelWaitlistedBookingShouldNotPromoteNext() {
        User user = mock(User.class);
        when(user.getId()).thenReturn(1L);

        Booking booking = mock(Booking.class);
        when(bookingRepository.findById(1L)).thenReturn(Optional.of(booking));
        when(currentUser.get()).thenReturn(user);
        when(booking.getUser()).thenReturn(user);
        when(booking.getBookingStatus()).thenReturn(BookingStatus.WAITLISTED);

        bookingService.cancel(1L);

        verify(booking).setBookingStatus(BookingStatus.CANCELLED);
        verify(bookingRepository).save(booking);
        verify(waitlistService, never()).promoteNext(1L);
    }

    @Test
    void getMyBookingAnotherUsersBookingShouldThrowException() {
        User owner = mock(User.class);
        User current = mock(User.class);
        when(owner.getId()).thenReturn(2L);
        when(current.getId()).thenReturn(1L);

        Booking booking = mock(Booking.class);
        when(bookingRepository.findById(1L)).thenReturn(Optional.of(booking));
        when(currentUser.get()).thenReturn(current);
        when(booking.getUser()).thenReturn(owner);

        assertThrows(BusinessRuleException.class,
                () -> bookingService.getMyBooking(1L));
    }

    @Test
    void getMissingBookingShouldThrowException() {
        when(bookingRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class,
                () -> bookingService.getMyBooking(1L));
    }


}

