package apap.ti._5.flight_2306165660_be.repository.flight;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import apap.ti._5.flight_2306165660_be.model.flight.Airplane;

public interface AirplaneRepository extends JpaRepository<Airplane, String> {
    List<Airplane> findByIsDeleted(boolean bool);

    List<Airplane> findByAirline_Id(String airlineId);
}
