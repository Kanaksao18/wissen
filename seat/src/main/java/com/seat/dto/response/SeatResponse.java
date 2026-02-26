package com.seat.dto.response;

import com.seat.entity.Seat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SeatResponse {

    private Long id;
    private String seatNumber;
    private String floor;
    private String zone;
    private Boolean isActive;

    public static SeatResponse fromEntity(Seat s) {
        return SeatResponse.builder()
                .id(s.getId())
                .seatNumber(s.getSeatNumber())
                .floor(s.getFloor())
                .zone(s.getZone())
                .isActive(s.getIsActive())
                .build();
    }
}
