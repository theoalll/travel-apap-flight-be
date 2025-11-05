package apap.ti._5.flight_2306165660_be.service;

import java.util.List;

import apap.ti._5.flight_2306165660_be.dto.request.airline.AddUpdateAirlineDTO;
import apap.ti._5.flight_2306165660_be.dto.response.AirlineResponseDTO;

public interface AirlineService {
    AirlineResponseDTO createAirline(AddUpdateAirlineDTO addAirlineDTO);

    List<AirlineResponseDTO> getAllAirlines();

    List<AirlineResponseDTO> getActiveAirlines();

    AirlineResponseDTO getAirline(String id);

    AirlineResponseDTO updateAirline(AddUpdateAirlineDTO updateAirlineDTO);

    AirlineResponseDTO deleteAirline(String id);
}
