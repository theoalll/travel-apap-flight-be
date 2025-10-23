package apap.ti._5.flight_2306165660_be.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import apap.ti._5.flight_2306165660_be.model.Airline;

public interface AirlineRepository extends JpaRepository<Airline, String> {
    
}
