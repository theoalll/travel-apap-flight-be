package apap.ti._5.flight_2306165660_be.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import apap.ti._5.flight_2306165660_be.model.BookingPassenger;

public interface BookingPassengerRepository extends JpaRepository<BookingPassenger, UUID> {
    List<BookingPassenger> findByBooking_Id(String id);
}