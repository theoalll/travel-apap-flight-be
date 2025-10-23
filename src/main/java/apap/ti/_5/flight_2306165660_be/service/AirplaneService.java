package apap.ti._5.flight_2306165660_be.service;

import java.util.List;

import apap.ti._5.flight_2306165660_be.dto.request.airplane.AddUpdateAirplaneDTO;
import apap.ti._5.flight_2306165660_be.dto.response.AirplaneResponseDTO;

public interface AirplaneService {
    AirplaneResponseDTO createAirplane(AddUpdateAirplaneDTO addAirplaneDTO);

    List<AirplaneResponseDTO> getAllAirplanes();

    AirplaneResponseDTO getAirplane(String id);

    AirplaneResponseDTO updateAirplane(AddUpdateAirplaneDTO updateAirplaneDTO);

    AirplaneResponseDTO deleteAirplane(String id);
}
