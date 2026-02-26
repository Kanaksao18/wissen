package com.seat.util;

import com.seat.entity.Batch;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.EnumSet;
import java.util.Set;

public final class BatchWorkingDays {

    private static final Set<DayOfWeek> BATCH_A_DAYS = EnumSet.of(
            DayOfWeek.MONDAY,
            DayOfWeek.WEDNESDAY,
            DayOfWeek.FRIDAY
    );

    private static final Set<DayOfWeek> BATCH_B_DAYS = EnumSet.of(
            DayOfWeek.TUESDAY,
            DayOfWeek.THURSDAY
    );

    private BatchWorkingDays() {
    }

    public static boolean isWorkingDayForBatch(Batch.BatchName batch, LocalDate date) {
        DayOfWeek day = date.getDayOfWeek();
        return switch (batch) {
            case A -> BATCH_A_DAYS.contains(day);
            case B -> BATCH_B_DAYS.contains(day);
        };
    }

    public static Set<DayOfWeek> getWorkingDays(Batch.BatchName batch) {
        return switch (batch) {
            case A -> EnumSet.copyOf(BATCH_A_DAYS);
            case B -> EnumSet.copyOf(BATCH_B_DAYS);
        };
    }
}
