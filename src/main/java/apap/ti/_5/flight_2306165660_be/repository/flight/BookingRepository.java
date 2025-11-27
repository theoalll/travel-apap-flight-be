package apap.ti._5.flight_2306165660_be.repository.flight;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import apap.ti._5.flight_2306165660_be.model.flight.Booking;

public interface BookingRepository extends JpaRepository<Booking, String> {
    List<Booking> findByIdStartingWith(String prefix);

    List<Booking> findByFlight_Id(String flightId);

    List<Booking> findByCreatedAtBetween(LocalDateTime startOfMonth, LocalDateTime endOfMonth);

    int countByCreatedAtBetween(LocalDateTime start, LocalDateTime end);

    int countByFlight_IdAndStatus(String flightId, int status);
}
