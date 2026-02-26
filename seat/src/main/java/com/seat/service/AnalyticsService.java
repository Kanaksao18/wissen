package com.seat.service;

import com.seat.dto.response.UtilizationAnalyticsResponse;
import com.seat.entity.Booking;
import com.seat.repository.BookingRepository;
import com.seat.repository.SeatRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AnalyticsService {

    private final BookingRepository bookingRepository;
    private final SeatRepository seatRepository;

    public AnalyticsService(BookingRepository bookingRepository, SeatRepository seatRepository) {
        this.bookingRepository = bookingRepository;
        this.seatRepository = seatRepository;
    }

    @Transactional(readOnly = true)
    public UtilizationAnalyticsResponse getUtilizationAnalytics(LocalDate fromDate, LocalDate toDate) {
        int totalSeats = seatRepository.findByIsActiveTrueOrderBySeatNumber().size();
        List<Booking> bookings = bookingRepository.findByBookingDateBetweenOrderByBookingDateAsc(fromDate, toDate);

        Map<LocalDate, List<Booking>> byDate = bookings.stream()
                .collect(Collectors.groupingBy(Booking::getBookingDate));

        List<UtilizationAnalyticsResponse.DailyUtilization> dailyUtilization = new ArrayList<>();
        double sumPercent = 0;
        int daysCount = 0;
        for (LocalDate d = fromDate; !d.isAfter(toDate); d = d.plusDays(1)) {
            List<Booking> dayBookings = byDate.getOrDefault(d, List.of());
            int bookedCount = dayBookings.size();
            double utilizationPercent = totalSeats > 0 ? (100.0 * bookedCount / totalSeats) : 0;
            sumPercent += utilizationPercent;
            daysCount++;

            Map<String, Integer> byBatch = new HashMap<>();
            for (Booking b : dayBookings) {
                String batchName = b.getEmployee().getBatch().getBatchName().name();
                byBatch.merge(batchName, 1, Integer::sum);
            }

            dailyUtilization.add(new UtilizationAnalyticsResponse.DailyUtilization(
                    d, bookedCount, totalSeats, utilizationPercent, byBatch
            ));
        }
        double averageUtilizationPercent = daysCount > 0 ? sumPercent / daysCount : 0;

        return UtilizationAnalyticsResponse.builder()
                .totalSeats(totalSeats)
                .fromDate(fromDate)
                .toDate(toDate)
                .dailyUtilization(dailyUtilization)
                .averageUtilizationPercent(averageUtilizationPercent)
                .build();
    }
}
