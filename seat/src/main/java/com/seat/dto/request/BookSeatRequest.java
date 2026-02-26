package com.seat.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookSeatRequest {

    @NotNull(message = "Seat ID is required")
    private Long seatId;

    @NotNull(message = "Booking date is required")
    private LocalDate bookingDate;
}
