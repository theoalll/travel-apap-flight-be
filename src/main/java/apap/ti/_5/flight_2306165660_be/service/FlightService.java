package apap.ti._5.flight_2306165660_be.service;

import java.util.List;

import apap.ti._5.flight_2306165660_be.dto.request.flight.AddUpdateFlightDTO;
import apap.ti._5.flight_2306165660_be.dto.response.FlightResponseDTO;

public interface FlightService {
    FlightResponseDTO createFlight(AddUpdateFlightDTO addFlightDTO);

    List<FlightResponseDTO> getAllFlights();

    FlightResponseDTO getFlight(String id);

    FlightResponseDTO updateFlight(AddUpdateFlightDTO updateFlightDTO);

    FlightResponseDTO deleteFlight(String id);
}
