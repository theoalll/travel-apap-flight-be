package apap.ti._5.flight_2306165660_be.repository.flight;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import apap.ti._5.flight_2306165660_be.model.flight.Flight;

public interface FlightRepository extends JpaRepository<Flight, String> {
    List<Flight> findByIdStartingWith(String code);

    List<Flight> findByAirplane_Id(String code);

    List<Flight> findByAirline_Id(String code);

    List<Flight> findByIsDeleted(boolean bool);

    List<Flight> findByDepartureTimeBetween(LocalDateTime startTime, LocalDateTime endTime);

    List<Flight> findByDepartureTimeBetweenAndIsDeletedAndStatusIn(LocalDateTime start, LocalDateTime end, boolean isDeleted, List<Integer> statusList);
}
