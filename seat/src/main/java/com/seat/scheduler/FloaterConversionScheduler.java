package com.seat.scheduler;

import com.seat.repository.BookingRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

@Component
public class FloaterConversionScheduler {

    private static final Logger log = LoggerFactory.getLogger(FloaterConversionScheduler.class);

    private final BookingRepository bookingRepository;

    public FloaterConversionScheduler(BookingRepository bookingRepository) {
        this.bookingRepository = bookingRepository;
    }

    @Scheduled(cron = "0 0 15 * * ?")
    @Transactional(readOnly = true)
    public void onFloaterCutoffTime() {
        LocalDate today = OffsetDateTime.now(ZoneOffset.UTC).toLocalDate();
        List<?> todayBookings = bookingRepository.findByBookingDate(today);
        log.info("Floater window opened for date {}. Total bookings for today: {}. Unbooked seats are now available to all batches.",
                today, todayBookings.size());
    }
}
