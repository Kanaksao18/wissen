package com.seat.controller;

import com.seat.dto.request.BookSeatRequest;
import com.seat.dto.request.ReleaseSeatRequest;
import com.seat.dto.response.BookingResponse;
import com.seat.service.BookingService;
import com.seat.service.CurrentUserService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/bookings")
public class BookingController {

    private final BookingService bookingService;
    private final CurrentUserService currentUserService;

    public BookingController(BookingService bookingService, CurrentUserService currentUserService) {
        this.bookingService = bookingService;
        this.currentUserService = currentUserService;
    }

    @PostMapping
    public ResponseEntity<BookingResponse> bookSeat(@Valid @RequestBody BookSeatRequest request) {
        Long employeeId = currentUserService.getCurrentUserId();
        BookingResponse response = bookingService.bookSeat(employeeId, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/release")
    public ResponseEntity<Void> releaseSeat(@Valid @RequestBody ReleaseSeatRequest request) {
        Long employeeId = currentUserService.getCurrentUserId();
        bookingService.releaseSeat(employeeId, request);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/my")
    public ResponseEntity<List<BookingResponse>> getMyBookings(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        Long employeeId = currentUserService.getCurrentUserId();
        List<BookingResponse> bookings = bookingService.getMyBookings(employeeId, from, to);
        return ResponseEntity.ok(bookings);
    }
}
