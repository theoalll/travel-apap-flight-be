package apap.ti._5.flight_2306165660_be.service.flight;

import java.util.List;
import java.util.UUID;

import apap.ti._5.flight_2306165660_be.dto.flight.request.flight.AddFlightDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.request.flight.UpdateFlightDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.response.FlightResponseDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.response.FlightScheduleReminderDTO;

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

    List<FlightScheduleReminderDTO> getFlightReminder(Integer interval, UUID customerId);
}
