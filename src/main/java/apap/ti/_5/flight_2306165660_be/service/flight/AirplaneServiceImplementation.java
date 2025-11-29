package apap.ti._5.flight_2306165660_be.service.flight;

import java.util.Comparator;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import apap.ti._5.flight_2306165660_be.dto.flight.request.airplane.AddAirplaneDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.request.airplane.UpdateAirplaneDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.response.AirplaneResponseDTO;
import apap.ti._5.flight_2306165660_be.model.flight.Airline;
import apap.ti._5.flight_2306165660_be.model.flight.Airplane;
import apap.ti._5.flight_2306165660_be.model.flight.Flight;
import apap.ti._5.flight_2306165660_be.repository.flight.AirlineRepository;
import apap.ti._5.flight_2306165660_be.repository.flight.AirplaneRepository;
import apap.ti._5.flight_2306165660_be.repository.flight.FlightRepository;
import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class AirplaneServiceImplementation implements AirplaneService {
    private AirplaneRepository airplaneRepository;
    private AirlineRepository airlineRepository;
    private FlightRepository flightRepository;

    /**
     * Create a new airplane.
     * 
     * @param addAirplaneDTO The new airplane data.
     * @return ResponseEntity containing BaseResponseDTO with AirplaneResponseDTO.
     */
    @Override
    public AirplaneResponseDTO createAirplane(AddAirplaneDTO addAirplaneDTO) {
        String airplaneId;

        do {
            airplaneId = airplaneIdGenerator(addAirplaneDTO.getAirlineId());
        } while (airplaneId!= null && airplaneRepository.existsById(airplaneId));

        if (airplaneId == null) return AirplaneResponseDTO.builder().message("Failed to create airplane. AirplaneId generation is failed.").build();

        String airlineId = addAirplaneDTO.getAirlineId();
        if (airlineId == null) return AirplaneResponseDTO.builder().message("Failed to create airplane. Airline id is null.").build();

        Airline airline = airlineRepository.findById(airlineId).orElse(null);
        if (airline == null) return AirplaneResponseDTO.builder().message("Failed to create airplane. Airline not found.").build();
        
        Airplane airplane = Airplane.builder()
            .id(airplaneId)
            .airline(airline)
            .model(addAirplaneDTO.getModel())
            .seatCapacity(addAirplaneDTO.getSeatCapacity())
            .manufactureYear(addAirplaneDTO.getManufactureYear())
            .build();
        
        if (airplane == null) return AirplaneResponseDTO.builder().message("Failed to create airplane. Cannot create new airplane.").build();
        
        return convertToAirplaneResponseDTO(airplaneRepository.save(airplane));
    }


    /**
     * Revive an airplane by its id.
     * 
     * @param id The id of the airplane to be revived.
     * @return ResponseEntity containing BaseResponseDTO with AirplaneResponseDTO.
     */
    @Override
    public AirplaneResponseDTO reviveAirplane(String id) {
        if (id == null) {
            return AirplaneResponseDTO.builder().message("Failed to revive airplane. Airplane id is null.").build();
        }

        Airplane airplane = airplaneRepository.findById(id).orElse(null);
        if (airplane == null) {
            return AirplaneResponseDTO.builder().message("Failed to revive airplane. Airplane with id " + id + " not found.").build();
        }
        
        airplane = airplane.toBuilder()
            .isDeleted(false)
            .build();
        
        if (airplane == null) {
            return AirplaneResponseDTO.builder().message("Failed to revive airplane. Cannot revive airplane with id " + id + ".").build();
        }
        
        return convertToAirplaneResponseDTO(airplaneRepository.save(airplane));
    }

    /**
     * Retrieve all airplanes data.
     * 
     * @return List of AirplaneResponseDTO sorted by id.
     */
    @Override
    public List<AirplaneResponseDTO> getAllAirplanes(){
        List<Airplane> allAirplanes = airplaneRepository.findAll();
        
        return allAirplanes.stream()
            .sorted(Comparator.comparing(Airplane::getId))
            .map(this::convertToAirplaneResponseDTO)
            .collect(Collectors.toList());
    }

    /**
     * Retrieve all active airplanes data.
     * 
     * @return List of AirplaneResponseDTO sorted by id.
     */
    @Override
    public List<AirplaneResponseDTO> getActiveAirplanes(){
        List<Airplane> allAirplanes = airplaneRepository.findByIsDeleted(false);
        
        return allAirplanes.stream()
            .sorted(Comparator.comparing(Airplane::getId))
            .map(this::convertToAirplaneResponseDTO)
            .collect(Collectors.toList());
    }

    /**
     * Retrieve an airplane by its id.
     * 
     * @param id The id of the airplane to be retrieved.
     * @return AirplaneResponseDTO containing the airplane data if found, otherwise null.
     */
    @Override
    public AirplaneResponseDTO getAirplane(String id){
        if (id == null) return AirplaneResponseDTO.builder().message("Failed to get airplane. Airplane id is null.").build();
        return convertToAirplaneResponseDTO(airplaneRepository.findById(id).orElse(null));
    }

    /**
     * Update an existing airplane.
     * 
     * @param updateAirplaneDTO The updated airplane data.
     * @return ResponseEntity containing BaseResponseDTO with AirplaneResponseDTO.
     */
    @Override
    public AirplaneResponseDTO updateAirplane(UpdateAirplaneDTO updateAirplaneDTO) {
        String airplaneId = updateAirplaneDTO.getId();
        String airlineId = updateAirplaneDTO.getAirlineId();

        if (airplaneId == null) return AirplaneResponseDTO.builder().message("Failed to update airplane. Airplane id is null.").build();
        if (airlineId == null) return AirplaneResponseDTO.builder().message("Failed to update airplane. Airline id is null.").build();

        Airplane airplane = airplaneRepository.findById(airplaneId).orElse(null);
        if (airplane == null) return AirplaneResponseDTO.builder().message("Failed to update airplane. Airplane with id " + airplaneId + " not found.").build();

        Airline airline = airlineRepository.findById(airlineId).orElse(null);
        if (airline == null) return AirplaneResponseDTO.builder().message("Failed to update airplane. Airline with id " + airlineId + " not found.").build();

        if (airplane.isDeleted()) return null;

        airplane = airplane.toBuilder()
            .id(updateAirplaneDTO.getId())
            .airline(airline)
            .model(updateAirplaneDTO.getModel())
            .seatCapacity(updateAirplaneDTO.getSeatCapacity())
            .manufactureYear(updateAirplaneDTO.getManufactureYear())
            .build();

        if (airplane == null) return AirplaneResponseDTO.builder().message("Failed to update airplane. Cannot update airplane with id " + airplaneId + ".").build();

        return convertToAirplaneResponseDTO(airplaneRepository.save(airplane));
    }

    /**
     * Delete an existing airplane by its id.
     * 
     * @param id The id of the airplane to be deleted.
     * @return AirplaneResponseDTO containing the deleted airplane data if found, otherwise null.
     */
    @Override
    public AirplaneResponseDTO deleteAirplane(String id){
        if (id == null) return AirplaneResponseDTO.builder().message("Failed to delete airplane. Airplane id is null.").build();

        Airplane airplane = airplaneRepository.findById(id).orElse(null);
        
        String message = "Failed to delete airplane.\n";
        boolean inUse = false;
        
        if (airplane == null || airplane.isDeleted()) {
            message = "Airplane with ID " + id + " does not exists/already deleted.";
            return AirplaneResponseDTO.builder().message(message).build();
        }
        
        List<Flight> flights = flightRepository.findByAirplane_Id(airplane.getId());
        for (Flight flight : flights) {
            String statusText = null;

            if (flight.getStatus() == 1) {
                statusText = "Scheduled";
            } else if (flight.getStatus() == 2) {
                statusText = "In Flight";
            } else if (flight.getStatus() == 4) {
                statusText = "Delayed";
            }

            if (statusText != null) {
                message += "Airplane is still in use for flight "
                        + flight.getId()
                        + " (" + flight.getOriginAirport().getCode()
                        + " - " + flight.getDestinationAirport().getCode()
                        + "). Status: " + statusText + "\n";
                inUse = true;
            }
        }
        if (inUse) {
            return convertToAirplaneResponseDTO(airplane, message);
        }

        for (Flight flight : flights) {
            flight.setStatus(5);
            flight.setDeleted(true);
            flightRepository.save(flight);
        }

        if (flights == null) 
            return AirplaneResponseDTO.builder().message("Failed to delete airplane. Cannot delete airplane with id " + id + ".").build();

        flightRepository.deleteAll(flights);
        airplaneRepository.delete(airplane);

        return convertToAirplaneResponseDTO(airplane, "Airplane deleted successfully");
    }

    /**
     * Generate a random unique id for an airplane.
     * 
     * @param airlineId The id of the airplane.
     * @return A random unique id for the airplane.
     */
    private String airplaneIdGenerator(String airlineId) {
        Random random = new Random();
        StringBuilder idBuilder = new StringBuilder();

        for (int j = 0; j < 3; j++) {
            char randomChar = (char) ('A' + random.nextInt(26));
            idBuilder.append(randomChar);
        }

        return airlineId + "-" + idBuilder.toString();
    }

    private AirplaneResponseDTO convertToAirplaneResponseDTO(Airplane airplane) {
        return convertToAirplaneResponseDTO(airplane, "");
    }

    /**
     * Convert an Airplane object to an AirplaneResponseDTO object.
     * 
     * @param airplane The Airplane object to be converted.
     * @param message The message to be returned with the response.
     * @return The converted AirplaneResponseDTO object.
     */
    private AirplaneResponseDTO convertToAirplaneResponseDTO(Airplane airplane, String message) {
        if (airplane == null) {
            return null;
        }

        String status;

        if (airplane.isDeleted()) {
            status = "Inactive";
        } else {
            status = "Active";
        };

        return AirplaneResponseDTO.builder()
            .id(airplane.getId())
            .airlineId(airplane.getAirline().getId())
            .airlineName(airplane.getAirline().getName())
            .model(airplane.getModel())
            .seatCapacity(airplane.getSeatCapacity())
            .manufactureYear(airplane.getManufactureYear())
            .createdAt(airplane.getCreatedAt())
            .updatedAt(airplane.getUpdatedAt())
            .status(status)
            .message(message)
            .build();
    }
}
