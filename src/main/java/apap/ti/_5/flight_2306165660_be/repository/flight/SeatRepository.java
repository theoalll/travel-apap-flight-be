package apap.ti._5.flight_2306165660_be.repository.flight;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import apap.ti._5.flight_2306165660_be.model.flight.Seat;

public interface SeatRepository extends JpaRepository<Seat, Integer> {
    
    List<Seat> findByClassFlight_Flight_Id(String flightId);

    List<Seat> findBySeatCodeStartingWithAndClassFlight_Flight_Id(String prefix, String flightId);

    List<Seat> findByClassFlight_Id(int classFlightId);
}