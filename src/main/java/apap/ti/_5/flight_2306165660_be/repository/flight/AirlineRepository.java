package apap.ti._5.flight_2306165660_be.repository.flight;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import apap.ti._5.flight_2306165660_be.model.flight.Airline;

public interface AirlineRepository extends JpaRepository<Airline, String> {
    List<Airline> findByIsDeleted(boolean isDeleted);
}
