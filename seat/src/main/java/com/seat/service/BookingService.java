package com.seat.service;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.seat.config.BookingProperties;
import com.seat.dto.request.BookSeatRequest;
import com.seat.dto.request.ReleaseSeatRequest;
import com.seat.dto.response.BookingResponse;
import com.seat.entity.Booking;
import com.seat.entity.Employee;
import com.seat.entity.Seat;
import com.seat.exception.BusinessRuleException;
import com.seat.exception.ResourceNotFoundException;
import com.seat.repository.BookingRepository;
import com.seat.repository.EmployeeRepository;
import com.seat.repository.SeatRepository;
import com.seat.util.BatchWorkingDays;

@Service
public class BookingService {

    private static final Logger log = LoggerFactory.getLogger(BookingService.class);

    private final BookingRepository bookingRepository;
    private final SeatRepository seatRepository;
    private final EmployeeRepository employeeRepository;
    private final BookingProperties bookingProperties;

    public BookingService(BookingRepository bookingRepository,
                          SeatRepository seatRepository,
                          EmployeeRepository employeeRepository,
                          BookingProperties bookingProperties) {
        this.bookingRepository = bookingRepository;
        this.seatRepository = seatRepository;
        this.employeeRepository = employeeRepository;
        this.bookingProperties = bookingProperties;
    }

    /**
     * Book a seat for the authenticated employee. Concurrency-safe via PESSIMISTIC_WRITE on seat.
     */
    @Transactional
    public BookingResponse bookSeat(Long employeeId, BookSeatRequest request) {
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", "id", employeeId));
        Seat seat = seatRepository.findByIdForUpdate(request.getSeatId())
                .orElseThrow(() -> new ResourceNotFoundException("Seat", "id", request.getSeatId()));
        LocalDate date = request.getBookingDate();

        validateBookingDate(date);
        validateOneSeatPerDay(employeeId, date);
        validateBatchWorkingDay(employee, date);
        validateSeatNotAlreadyBooked(seat.getId(), date);
        boolean isFloaterWindow = isAfterFloaterCutoff(date);
        if (isFloaterWindow) {
            // After 3 PM: any employee can book unbooked (floater) seats
            // No batch restriction
        } else {
            // Before 3 PM: only current batch can book (assigned seats only)
            if (!BatchWorkingDays.isWorkingDayForBatch(employee.getBatch().getBatchName(), date)) {
                throw new BusinessRuleException(
                        "You can book only on your batch working days. Your batch: " + employee.getBatch().getBatchName());
            }
        }

        Booking.BookingType type = isFloaterWindow ? Booking.BookingType.FLOATER : Booking.BookingType.ASSIGNED;
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        Booking booking = Booking.builder()
                .employee(employee)
                .seat(seat)
                .bookingDate(date)
                .bookingType(type)
                .createdAt(now)
                .updatedAt(now)
                .build();
        booking = bookingRepository.save(booking);
        log.info("Booking created: employeeId={}, seatId={}, date={}, type={}", employeeId, seat.getId(), date, type);
        return BookingResponse.fromEntity(booking);
    }

    @Transactional
    public void releaseSeat(Long employeeId, ReleaseSeatRequest request) {
        LocalDate date = request.getBookingDate();
        Booking booking = bookingRepository.findByEmployeeIdAndDate(employeeId, date)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No booking found for date " + date + ". Nothing to release."));
        bookingRepository.delete(booking);
        log.info("Booking released: employeeId={}, date={}", employeeId, date);
    }

    @Transactional(readOnly = true)
public List<BookingResponse> getMyBookings(Long employeeId, LocalDate from, LocalDate to) {

    LocalDate effectiveFrom = (from != null) ? from : LocalDate.now();
    LocalDate effectiveTo = (to != null)
            ? to
            : effectiveFrom.plusDays(bookingProperties.getMaxDaysInAdvance());

    List<Booking> bookings =
            bookingRepository.findByEmployeeIdAndDateFrom(employeeId, effectiveFrom);

    return bookings.stream()
            .filter(b -> !b.getBookingDate().isAfter(effectiveTo))
            .map(BookingResponse::fromEntity)
            .collect(Collectors.toList());
}

    private void validateBookingDate(LocalDate date) {
        LocalDate today = LocalDate.now();
        if (date.isBefore(today)) {
            throw new BusinessRuleException("Cannot book a seat for a past date.");
        }
        LocalDate maxAllowed = today.plusDays(bookingProperties.getMaxDaysInAdvance());
        if (date.isAfter(maxAllowed)) {
            throw new BusinessRuleException(
                    "Booking is allowed maximum " + bookingProperties.getMaxDaysInAdvance() + " days in advance.");
        }
    }

    private void validateOneSeatPerDay(Long employeeId, LocalDate date) {
        if (bookingRepository.existsByEmployeeIdAndBookingDate(employeeId, date)) {
            throw new BusinessRuleException("You can book only one seat per day. You already have a booking for " + date + ".");
        }
    }

    private void validateBatchWorkingDay(Employee employee, LocalDate date) {
        if (!BatchWorkingDays.isWorkingDayForBatch(employee.getBatch().getBatchName(), date)) {
            throw new BusinessRuleException(
                    "You can book only on your batch working days. Batch " + employee.getBatch().getBatchName() +
                            " works on Mon/Wed/Fri (A) or Tue/Thu (B).");
        }
    }

    private void validateSeatNotAlreadyBooked(Long seatId, LocalDate date) {
        if (bookingRepository.existsBySeatIdAndBookingDate(seatId, date)) {
            throw new BusinessRuleException("This seat is already booked for the selected date.");
        }
    }

    /**
     * For a given date, if we're "after" 3 PM on that date (in the application's timezone),
     * unbooked seats become floaters. We consider "after 3 PM" as: current date is after the booking date,
     * OR (current date equals booking date and current hour >= 15).
     * Actually: "Before 3 PM: only current batch. After 3 PM: floaters."
     * So the rule is about *when* the booking is made: if it's before 3 PM *today* (or on the booking date?), 
     * only batch employees can book. After 3 PM, floaters open. So we use *today's* time for the cutoff.
     */
    public boolean isAfterFloaterCutoff(LocalDate bookingDate) {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        LocalDate today = now.toLocalDate();
        if (bookingDate.isAfter(today)) {
            return false; // Future date: no floater yet
        }
        if (bookingDate.isBefore(today)) {
            return true; // Past date: treat as floater window (shouldn't book past)
        }
        return now.getHour() >= bookingProperties.getFloaterCutoffHour();
    }
}
