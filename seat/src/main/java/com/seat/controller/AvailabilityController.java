package com.seat.controller;

import com.seat.dto.response.DailyAvailabilityResponse;
import com.seat.dto.response.WeeklyAvailabilityResponse;
import com.seat.service.AvailabilityService;
import com.seat.service.CurrentUserService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/availability")
public class AvailabilityController {

    private final AvailabilityService availabilityService;
    private final CurrentUserService currentUserService;

    public AvailabilityController(AvailabilityService availabilityService, CurrentUserService currentUserService) {
        this.availabilityService = availabilityService;
        this.currentUserService = currentUserService;
    }

    @GetMapping("/daily")
    public ResponseEntity<DailyAvailabilityResponse> getDailyAvailability(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        Long employeeId = currentUserService.getCurrentUserId();
        DailyAvailabilityResponse response = availabilityService.getAvailabilityForDate(employeeId, date);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/weekly")
    public ResponseEntity<WeeklyAvailabilityResponse> getWeeklyAvailability(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate) {
        Long employeeId = currentUserService.getCurrentUserId();
        WeeklyAvailabilityResponse response = availabilityService.getWeeklyAvailability(employeeId, startDate);
        return ResponseEntity.ok(response);
    }
}
