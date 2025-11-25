package apap.ti._5.flight_2306165660_be.service.flight;

import java.util.List;

import apap.ti._5.flight_2306165660_be.dto.flight.request.airline.AddUpdateAirlineDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.response.AirlineResponseDTO;

public interface AirlineService {
    AirlineResponseDTO createAirline(AddUpdateAirlineDTO addAirlineDTO);

    List<AirlineResponseDTO> getAllAirlines();

    List<AirlineResponseDTO> getActiveAirlines();

    AirlineResponseDTO getAirline(String id);

    AirlineResponseDTO updateAirline(AddUpdateAirlineDTO updateAirlineDTO);

    AirlineResponseDTO deleteAirline(String id);
}
