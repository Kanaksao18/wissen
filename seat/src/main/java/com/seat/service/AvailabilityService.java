package com.seat.service;

import com.seat.dto.response.BookingResponse;
import com.seat.dto.response.DailyAvailabilityResponse;
import com.seat.dto.response.SeatResponse;
import com.seat.dto.response.WeeklyAvailabilityResponse;
import com.seat.entity.Booking;
import com.seat.entity.Seat;
import com.seat.exception.ResourceNotFoundException;
import com.seat.repository.BookingRepository;
import com.seat.repository.EmployeeRepository;
import com.seat.repository.SeatRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AvailabilityService {

    private final SeatRepository seatRepository;
    private final BookingRepository bookingRepository;
    private final EmployeeRepository employeeRepository;
    private final BookingService bookingService;

    public AvailabilityService(SeatRepository seatRepository,
                               BookingRepository bookingRepository,
                               EmployeeRepository employeeRepository,
                               BookingService bookingService) {
        this.seatRepository = seatRepository;
        this.bookingRepository = bookingRepository;
        this.employeeRepository = employeeRepository;
        this.bookingService = bookingService;
    }

    @Transactional(readOnly = true)
    public DailyAvailabilityResponse getAvailabilityForDate(Long employeeId, LocalDate date) {
        // verify employee exists before proceeding
        employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", "id", employeeId));
        List<Seat> allSeats = seatRepository.findByIsActiveTrueOrderBySeatNumber();
        List<Long> bookedSeatIds = bookingRepository.findBookedSeatIdsByDate(date);
        List<Booking> bookings = bookingRepository.findByBookingDate(date);

        boolean floaterWindow = bookingService.isAfterFloaterCutoff(date);
        List<Seat> availableSeats;
        if (floaterWindow) {
            availableSeats = allSeats.stream()
                    .filter(s -> !bookedSeatIds.contains(s.getId()))
                    .collect(Collectors.toList());
        } else {
            // Before 3 PM: only seats that are unbooked are "available" for the batch that works that day
            availableSeats = allSeats.stream()
                    .filter(s -> !bookedSeatIds.contains(s.getId()))
                    .collect(Collectors.toList());
        }

        List<BookingResponse> bookingResponses = bookings.stream()
                .map(BookingResponse::fromEntity)
                .collect(Collectors.toList());
        List<SeatResponse> availableSeatResponses = availableSeats.stream()
                .map(SeatResponse::fromEntity)
                .collect(Collectors.toList());

        return DailyAvailabilityResponse.builder()
                .date(date)
                .availableSeats(availableSeatResponses)
                .bookings(bookingResponses)
                .totalSeats(allSeats.size())
                .bookedCount(bookings.size())
                .availableCount(availableSeats.size())
                .build();
    }

    @Transactional(readOnly = true)
    public WeeklyAvailabilityResponse getWeeklyAvailability(Long employeeId, LocalDate startDate) {
        List<DailyAvailabilityResponse> days = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            LocalDate date = startDate.plusDays(i);
            if (employeeId != null) {
                days.add(getAvailabilityForDate(employeeId, date));
            } else {
                days.add(getAvailabilityForDatePublic(date));
            }
        }
        return WeeklyAvailabilityResponse.builder()
                .days(days)
                .build();
    }

    @Transactional(readOnly = true)
    public DailyAvailabilityResponse getAvailabilityForDatePublic(LocalDate date) {
        List<Seat> allSeats = seatRepository.findByIsActiveTrueOrderBySeatNumber();
        List<Long> bookedSeatIds = bookingRepository.findBookedSeatIdsByDate(date);
        List<Booking> bookings = bookingRepository.findByBookingDate(date);
        List<Seat> availableSeats = allSeats.stream()
                .filter(s -> !bookedSeatIds.contains(s.getId()))
                .collect(Collectors.toList());
        return DailyAvailabilityResponse.builder()
                .date(date)
                .availableSeats(availableSeats.stream().map(SeatResponse::fromEntity).collect(Collectors.toList()))
                .bookings(bookings.stream().map(BookingResponse::fromEntity).collect(Collectors.toList()))
                .totalSeats(allSeats.size())
                .bookedCount(bookings.size())
                .availableCount(availableSeats.size())
                .build();
    }
}
