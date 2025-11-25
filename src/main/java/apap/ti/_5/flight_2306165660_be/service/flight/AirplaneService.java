package apap.ti._5.flight_2306165660_be.service.flight;

import java.util.List;

import apap.ti._5.flight_2306165660_be.dto.flight.request.airplane.AddAirplaneDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.request.airplane.UpdateAirplaneDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.response.AirplaneResponseDTO;

public interface AirplaneService {
    AirplaneResponseDTO createAirplane(AddAirplaneDTO addAirplaneDTO);

    AirplaneResponseDTO reviveAirplane(String id);

    List<AirplaneResponseDTO> getAllAirplanes();

    List<AirplaneResponseDTO> getActiveAirplanes();

    AirplaneResponseDTO getAirplane(String id);

    AirplaneResponseDTO updateAirplane(UpdateAirplaneDTO updateAirplaneDTO);

    AirplaneResponseDTO deleteAirplane(String id);
}
