package apap.ti._5.flight_2306165660_be.service.flight;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import apap.ti._5.flight_2306165660_be.dto.flight.request.passenger.AddPassangerDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.request.passenger.UpdatePassengerDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.response.PassengerResponseDTO;
import apap.ti._5.flight_2306165660_be.model.flight.Passenger;
import apap.ti._5.flight_2306165660_be.repository.flight.PassengerRepository;
import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class PassengerServiceImplementation implements PassengerService {
    private PassengerRepository passengerRepository;

    /**
     * Create a new passenger.
     * 
     * @param addPassengerDTO passenger data to be created
     * @return PassengerResponseDTO containing created passenger data, or error message if creation failed
     */
    public PassengerResponseDTO createPassenger(AddPassangerDTO addPassengerDTO){
        Passenger passenger = Passenger.builder()
                            .id(UUID.randomUUID())
                            .fullName(addPassengerDTO.getFullName())
                            .birthDate(addPassengerDTO.getBirthDate())
                            .gender(addPassengerDTO.getGender())
                            .idPassport(addPassengerDTO.getIdPassport())
                            .seatList(new ArrayList<>())
                            .build();
        if (passenger == null) {
            return PassengerResponseDTO.builder().message("Failed to create passenger. ").build();
        }
        
        return(convertToPassengerResponseDTO(passengerRepository.save(passenger), "Passenger with id " + passenger.getId() + " created successfully."));
    }

    /**
     * Retrieve all passengers data.
     * 
     * @return List of PassengerResponseDTO containing all passenger data
     */
    public List<PassengerResponseDTO> getAllPassengers(){
        List<Passenger> passengers = passengerRepository.findAll();

        return passengers.stream()
                .map(passenger -> convertToPassengerResponseDTO(passenger))
                .collect(Collectors.toList());
    }

    /**
     * Retrieve a passenger data by id.
     * 
     * @param id passenger id to be retrieved
     * @return PassengerResponseDTO containing passenger data, or error message if passenger not found
     */
    public PassengerResponseDTO getPassenger(UUID id){
        if (id == null) {
            return PassengerResponseDTO.builder().message("Failed to find passenger. ").build();
        }
        
        Passenger passenger = passengerRepository.findById(id).orElse(null);

        if (passenger == null) {
            return PassengerResponseDTO.builder().message("Failed to find passenger. Passenger with id " + id + " not found.").build();
        }

        return convertToPassengerResponseDTO(passenger);
    }

    /**
     * Update a passenger
     * 
     * @param updatePassengerDTO passenger data to be updated
     * @return PassengerResponseDTO containing passenger data, or error message if passenger not found
     */
    public PassengerResponseDTO updatePassenger(UpdatePassengerDTO updatePassengerDTO){
        UUID passengerId = updatePassengerDTO.getId();

        if (passengerId == null) {
            return PassengerResponseDTO.builder().message("Failed to update passenger. Passenger id is null").build();
        }

        Passenger passenger = passengerRepository.findById(passengerId).orElse(null);

        if (passenger == null) {
            return PassengerResponseDTO.builder().message("Failed to update passenger. Passenger with id " + passengerId + ") is not found. ").build();
        }

        passenger = passenger.toBuilder()
                            .id(UUID.randomUUID())
                            .fullName(updatePassengerDTO.getFullName())
                            .birthDate(updatePassengerDTO.getBirthDate())
                            .gender(updatePassengerDTO.getGender())
                            .idPassport(updatePassengerDTO.getIdPassport())
                            .build();
        if (passenger == null) {
            return PassengerResponseDTO.builder().message("Failed to update passenger. Check passenger data").build();
        }
        
        return(convertToPassengerResponseDTO(passengerRepository.save(passenger), "Passenger with id " + passenger.getId() + " updated successfully."));
    }

    /**
     * Delete a passenger by id.
     * 
     * @param id The id of the passenger to be deleted.
     * @return PassengerResponseDTO containing passenger data, or error message if passenger not found.
     */
    public PassengerResponseDTO deletePassenger(UUID id){
        if (id == null) {
            return PassengerResponseDTO.builder().message("Failed to delete passenger. Passenger id is null").build();
        }
        
        Passenger passenger = passengerRepository.findById(id).orElse(null);

        if (passenger == null) {
            return PassengerResponseDTO.builder().message("Failed to delete passenger. Passenger with id " + id + ") is not found. ").build();
        }

        passengerRepository.delete(passenger);

        return(convertToPassengerResponseDTO(passenger, "Passenger with id " + passenger.getId() + " deleted successfully."));
    }

    private PassengerResponseDTO convertToPassengerResponseDTO(Passenger passenger) {
        return convertToPassengerResponseDTO(passenger, "");
    }

    /**
     * Converts a Passenger object into a PassengerResponseDTO object.
     * 
     * @param passenger The Passenger object to be converted.
     * @param message The message to be included in the PassengerResponseDTO object.
     * @return A PassengerResponseDTO object containing passenger data, or null if passenger is null.
     */
    @Override
    public PassengerResponseDTO convertToPassengerResponseDTO(Passenger passenger, String message) {
        if (passenger == null) {
            return null;
        }

        return PassengerResponseDTO.builder()
            .id(passenger.getId())
            .fullName(passenger.getFullName())
            .birthDate(passenger.getBirthDate())
            .gender(passenger.getGender())
            .idPassport(passenger.getIdPassport())
            .listSeatId(passenger.getSeatList().stream().map(p -> p.getId()).toList())
            .listSeatCode(passenger.getSeatList().stream().map(p -> p.getSeatCode()).toList())
            .createdAt(passenger.getCreatedAt())
            .updatedAt(passenger.getUpdatedAt())
            .message(message)
            .build();
    }
}