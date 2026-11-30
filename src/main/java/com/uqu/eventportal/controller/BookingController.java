package com.uqu.eventportal.controller;

import com.uqu.eventportal.dto.BookingRequest;
import com.uqu.eventportal.dto.BookingResponse;
import com.uqu.eventportal.service.BookingService;
import com.uqu.eventportal.service.QrCodeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Owner: Layal (book, cancel, ticket, QR) + Durar (GET /me for the dashboard). Student only. */
@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;
    private final QrCodeService qrCodeService;

    public BookingController(BookingService bookingService, QrCodeService qrCodeService) {
        this.bookingService = bookingService;
        this.qrCodeService = qrCodeService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BookingResponse book(@Valid @RequestBody BookingRequest request) {
        return bookingService.book(request.workshopId());
    }

    @GetMapping("/me")
    public List<BookingResponse> myBookings() {
        return bookingService.myBookings();
    }

    @GetMapping("/{id}")
    public BookingResponse ticket(@PathVariable Long id) {
        return bookingService.getMyBooking(id);
    }

    /** The QR image of the ticket: <img src="/api/bookings/5/qr"> */
    @GetMapping(value = "/{id}/qr", produces = MediaType.IMAGE_PNG_VALUE)
    public byte[] qr(@PathVariable Long id) {
        BookingResponse booking = bookingService.getMyBooking(id);
        return qrCodeService.generatePng(booking.qrCodeHash(), 300);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancel(@PathVariable Long id) {
        bookingService.cancel(id);
    }
}
