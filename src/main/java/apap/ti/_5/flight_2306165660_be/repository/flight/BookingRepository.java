package apap.ti._5.flight_2306165660_be.repository.flight;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import apap.ti._5.flight_2306165660_be.model.flight.Booking;

public interface BookingRepository extends JpaRepository<Booking, String> {
    List<Booking> findByIdStartingWith(String prefix);

    List<Booking> findByFlight_Id(String flightId);

    List<Booking> findByEmail(String email);

    List<Booking> findByCreatedAtBetween(LocalDateTime startOfMonth, LocalDateTime endOfMonth);

    int countByCreatedAtBetween(LocalDateTime start, LocalDateTime end);

    int countByFlight_IdAndStatus(String flightId, int status);

    /**
     * Mencari statistik pemesanan per penerbangan berdasarkan periode waktu tertentu.
     * 
     * @param start awal periode waktu
     * @param end akhir periode waktu
     * @return list of objects containing flight id, count of bookings, and sum of total price
     */
    @Query("SELECT b.flight, COUNT(b), SUM(b.totalPrice) " +
           "FROM Booking b " +
           "WHERE b.createdAt BETWEEN :start AND :end " +
           "AND b.status IN (1, 2) " +
           "AND b.isDeleted = false " +
           "GROUP BY b.flight")
    List<Object[]> findBookingStatisticsPerFlight(
        @Param("start") LocalDateTime start, 
        @Param("end") LocalDateTime end
    );
}