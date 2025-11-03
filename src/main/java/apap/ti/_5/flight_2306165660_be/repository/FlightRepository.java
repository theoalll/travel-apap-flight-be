package apap.ti._5.flight_2306165660_be.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import apap.ti._5.flight_2306165660_be.model.Flight;

public interface FlightRepository extends JpaRepository<Flight, String> {
    public List<Flight> findByIdStartingWith(String code);

    public List<Flight> findByAirplane_Id(String code);
}
