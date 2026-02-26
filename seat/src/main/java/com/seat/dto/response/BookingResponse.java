package com.seat.dto.response;

import com.seat.entity.Booking;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.OffsetDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookingResponse {

    private Long id;
    private Long seatId;
    private String seatNumber;
    private LocalDate bookingDate;
    private String bookingType;
    private OffsetDateTime createdAt;

    public static BookingResponse fromEntity(Booking b) {
        return BookingResponse.builder()
                .id(b.getId())
                .seatId(b.getSeat().getId())
                .seatNumber(b.getSeat().getSeatNumber())
                .bookingDate(b.getBookingDate())
                .bookingType(b.getBookingType().name())
                .createdAt(b.getCreatedAt())
                .build();
    }
}
