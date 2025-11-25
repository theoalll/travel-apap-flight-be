package apap.ti._5.flight_2306165660_be.repository.flight;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import apap.ti._5.flight_2306165660_be.model.flight.Passenger;

public interface PassengerRepository extends JpaRepository<Passenger, UUID> {
    
}