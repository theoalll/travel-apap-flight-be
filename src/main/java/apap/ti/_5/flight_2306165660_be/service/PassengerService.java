package apap.ti._5.flight_2306165660_be.service;

import java.util.List;
import java.util.UUID;

import apap.ti._5.flight_2306165660_be.dto.request.passenger.AddPassangerDTO;
import apap.ti._5.flight_2306165660_be.dto.request.passenger.UpdatePassengerDTO;
import apap.ti._5.flight_2306165660_be.dto.response.PassengerResponseDTO;


public interface PassengerService {
    PassengerResponseDTO createPassenger(AddPassangerDTO addPassengerDTO);

    List<PassengerResponseDTO> getAllPassengers();

    PassengerResponseDTO getPassenger(UUID id);

    PassengerResponseDTO updatePassenger(UpdatePassengerDTO updatePassengerDTO);

    PassengerResponseDTO deletePassenger(UUID id);
}
