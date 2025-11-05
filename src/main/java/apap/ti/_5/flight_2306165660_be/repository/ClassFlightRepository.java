package apap.ti._5.flight_2306165660_be.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import apap.ti._5.flight_2306165660_be.model.ClassFlight;

public interface ClassFlightRepository extends JpaRepository<ClassFlight, Integer> {
    List<ClassFlight> findByFlight_Id(String flightId);
}
