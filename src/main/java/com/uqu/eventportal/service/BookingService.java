package com.uqu.eventportal.service;

import com.uqu.eventportal.dto.BookingResponse;
import com.uqu.eventportal.entity.Booking;
import com.uqu.eventportal.entity.BookingStatus;
import com.uqu.eventportal.entity.Workshop;
import com.uqu.eventportal.entity.WorkshopStatus;
import com.uqu.eventportal.exception.BusinessRuleException;
import com.uqu.eventportal.exception.NotFoundException;
import com.uqu.eventportal.repository.BookingRepository;
import com.uqu.eventportal.repository.WorkshopRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.List;
import java.util.UUID;

/** Owner: Layal — F-04 Booking & QR Ticket (+ cancel) */
@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final WorkshopRepository workshopRepository;
    private final WaitlistService waitlistService;
    private final CurrentUserService currentUser;

    public BookingService(BookingRepository bookingRepository, WorkshopRepository workshopRepository,
                          WaitlistService waitlistService, CurrentUserService currentUser) {
        this.bookingRepository = bookingRepository;
        this.workshopRepository = workshopRepository;
        this.waitlistService = waitlistService;
        this.currentUser = currentUser;
    }

    @Transactional
    public BookingResponse book(Long workshopId) {
        Workshop workshop = workshopRepository.findById(workshopId)
                .orElseThrow(() -> new NotFoundException("Workshop not found"));

        if (workshop.getStatus() != WorkshopStatus.PUBLISHED) {
            throw new BusinessRuleException("Workshop is not published");
        }

        var user = currentUser.get();

        if (bookingRepository.existsByUserIdAndWorkshopIdAndBookingStatusNot(
                user.getId(), workshopId, BookingStatus.CANCELLED)) {
            throw new BusinessRuleException("Already booked");
        }

        long confirmed = bookingRepository.countByWorkshopIdAndBookingStatus(
                workshopId, BookingStatus.CONFIRMED);

        Booking booking = new Booking();
        booking.setUser(user);
        booking.setWorkshop(workshop);
        booking.setBookingStatus(
                confirmed < workshop.getMaxCapacity()
                        ? BookingStatus.CONFIRMED
                        : BookingStatus.WAITLISTED
        );
        booking.setQrCodeHash(generateHash());

        return BookingResponse.from(bookingRepository.save(booking));
    }

    private String generateHash() {
        try {
            String uuid = UUID.randomUUID().toString();
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(uuid.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (Exception e) {
            throw new IllegalStateException("Could not generate QR hash", e);
        }
    }

    @Transactional
    public void cancel(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new NotFoundException("Booking not found"));

        var user = currentUser.get();

        if (!booking.getUser().getId().equals(user.getId())) {
            throw new BusinessRuleException("You can only cancel your own booking");
        }

        if (booking.getBookingStatus() == BookingStatus.CANCELLED) {
            throw new BusinessRuleException("Booking is already cancelled");
        }

        boolean wasConfirmed = booking.getBookingStatus() == BookingStatus.CONFIRMED;

        booking.setBookingStatus(BookingStatus.CANCELLED);
        bookingRepository.save(booking);

        if (wasConfirmed) {
            waitlistService.promoteNext(booking.getWorkshop().getId());
        }
    }
    @Transactional(readOnly = true)
    public List<BookingResponse> myBookings() {
        var user = currentUser.get();

        return bookingRepository.findByUserIdOrderByBookingTimeDesc(user.getId())
                .stream()
                .map(BookingResponse::from)
                .toList();
    }
    @Transactional(readOnly = true)
    public BookingResponse getMyBooking(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new NotFoundException("Booking not found"));

        var user = currentUser.get();

        if (!booking.getUser().getId().equals(user.getId())) {
            throw new BusinessRuleException("You can only view your own booking");
        }

        return BookingResponse.from(booking);
    }
}