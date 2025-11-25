package apap.ti._5.flight_2306165660_be.service.flight;

import java.util.List;
import java.util.UUID;

import apap.ti._5.flight_2306165660_be.dto.flight.request.passenger.AddPassangerDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.request.passenger.UpdatePassengerDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.response.PassengerResponseDTO;
import apap.ti._5.flight_2306165660_be.model.flight.Passenger;


public interface PassengerService {
    PassengerResponseDTO createPassenger(AddPassangerDTO addPassengerDTO);

    List<PassengerResponseDTO> getAllPassengers();

    PassengerResponseDTO getPassenger(UUID id);

    PassengerResponseDTO updatePassenger(UpdatePassengerDTO updatePassengerDTO);

    PassengerResponseDTO deletePassenger(UUID id);

    PassengerResponseDTO convertToPassengerResponseDTO(Passenger passenger, String message);
}
