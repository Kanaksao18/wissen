package com.seat.controller;

import com.seat.dto.response.BookingResponse;
import com.seat.dto.response.SeatResponse;
import com.seat.dto.response.WeeklyAvailabilityResponse;
import com.seat.service.AdminService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/seats")
    public ResponseEntity<List<SeatResponse>> getAllSeats() {
        List<SeatResponse> seats = adminService.getAllSeats();
        return ResponseEntity.ok(seats);
    }

    @GetMapping("/bookings")
    public ResponseEntity<List<BookingResponse>> getBookingsForDate(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        List<BookingResponse> bookings = adminService.getAllBookingsForDate(date);
        return ResponseEntity.ok(bookings);
    }

    @GetMapping("/availability/weekly")
    public ResponseEntity<WeeklyAvailabilityResponse> getWeeklyAvailability(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate) {
        WeeklyAvailabilityResponse response = adminService.getWeeklyAvailabilityAdmin(startDate);
        return ResponseEntity.ok(response);
    }
}
