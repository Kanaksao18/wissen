package com.seat.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UtilizationAnalyticsResponse {

    private int totalSeats;
    private LocalDate fromDate;
    private LocalDate toDate;
    private List<DailyUtilization> dailyUtilization;
    private double averageUtilizationPercent;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DailyUtilization {
        private LocalDate date;
        private int bookedCount;
        private int totalSeats;
        private double utilizationPercent;
        private Map<String, Integer> byBatch;
    }
}
