package com.seat.service;

import com.seat.dto.response.BookingResponse;
import com.seat.dto.response.SeatResponse;
import com.seat.dto.response.WeeklyAvailabilityResponse;
import com.seat.repository.BookingRepository;
import com.seat.repository.SeatRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AdminService {

    private final SeatRepository seatRepository;
    private final BookingRepository bookingRepository;
    private final AvailabilityService availabilityService;

    public AdminService(SeatRepository seatRepository,
                        BookingRepository bookingRepository,
                        AvailabilityService availabilityService) {
        this.seatRepository = seatRepository;
        this.bookingRepository = bookingRepository;
        this.availabilityService = availabilityService;
    }

    @Transactional(readOnly = true)
    public List<SeatResponse> getAllSeats() {
        return seatRepository.findByIsActiveTrueOrderBySeatNumber()
                .stream()
                .map(SeatResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<BookingResponse> getAllBookingsForDate(LocalDate date) {
        return bookingRepository.findByBookingDate(date)
                .stream()
                .map(BookingResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public WeeklyAvailabilityResponse getWeeklyAvailabilityAdmin(LocalDate startDate) {
        return availabilityService.getWeeklyAvailability(null, startDate);
    }
}

