package com.seat.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DailyAvailabilityResponse {

    private LocalDate date;
    private List<SeatResponse> availableSeats;
    private List<BookingResponse> bookings;
    private int totalSeats;
    private int bookedCount;
    private int availableCount;
}
