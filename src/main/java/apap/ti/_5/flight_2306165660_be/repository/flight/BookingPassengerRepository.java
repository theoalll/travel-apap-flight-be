package apap.ti._5.flight_2306165660_be.repository.flight;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import apap.ti._5.flight_2306165660_be.model.flight.BookingPassenger;

public interface BookingPassengerRepository extends JpaRepository<BookingPassenger, UUID> {
    List<BookingPassenger> findByBooking_Id(String id);

    Optional<BookingPassenger> findByPassenger_IdAndBooking_Id(UUID passengerId, String bookingId);
}