package com.seat.repository;

import com.seat.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    Optional<Booking> findByEmployeeIdAndBookingDate(Long employeeId, LocalDate bookingDate);

    Optional<Booking> findBySeatIdAndBookingDate(Long seatId, LocalDate bookingDate);

    boolean existsByEmployeeIdAndBookingDate(Long employeeId, LocalDate bookingDate);

    boolean existsBySeatIdAndBookingDate(Long seatId, LocalDate bookingDate);

    List<Booking> findByBookingDateBetweenOrderByBookingDateAsc(LocalDate start, LocalDate end);

    List<Booking> findByBookingDate(LocalDate date);

    @Query("SELECT b.seat.id FROM Booking b WHERE b.bookingDate = :date")
    List<Long> findBookedSeatIdsByDate(@Param("date") LocalDate date);

    @Query("SELECT b FROM Booking b WHERE b.bookingDate = :date AND b.employee.id = :employeeId")
    Optional<Booking> findByEmployeeIdAndDate(@Param("employeeId") Long employeeId, @Param("date") LocalDate date);

    @Query("SELECT b FROM Booking b WHERE b.employee.id = :employeeId AND b.bookingDate >= :from ORDER BY b.bookingDate")
    List<Booking> findByEmployeeIdAndDateFrom(@Param("employeeId") Long employeeId, @Param("from") LocalDate from);
}
