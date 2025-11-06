package apap.ti._5.flight_2306165660_be.service;

import java.util.List;

import apap.ti._5.flight_2306165660_be.dto.request.flight.AddFlightDTO;
import apap.ti._5.flight_2306165660_be.dto.request.flight.UpdateFlightDTO;
import apap.ti._5.flight_2306165660_be.dto.response.FlightResponseDTO;

public interface FlightService {
    FlightResponseDTO createFlight(AddFlightDTO addFlightDTO);

    List<FlightResponseDTO> getAllFlights(
            String originAirport,
            String destinationAirport,
            String airline,
            String status,
            String isInactive,
            String keyword
    );

    FlightResponseDTO getFlight(String id);

    FlightResponseDTO updateFlight(UpdateFlightDTO updateFlightDTO);

    FlightResponseDTO deleteFlight(String id);

    List<FlightResponseDTO> getByAirplane(String airplaneId);

    int getActiveFlightTodayQty();
}
