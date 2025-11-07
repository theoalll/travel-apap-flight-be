package apap.ti._5.flight_2306165660_be.service;

import java.util.Comparator;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import apap.ti._5.flight_2306165660_be.dto.request.airplane.AddAirplaneDTO;
import apap.ti._5.flight_2306165660_be.dto.request.airplane.UpdateAirplaneDTO;
import apap.ti._5.flight_2306165660_be.dto.response.AirplaneResponseDTO;
import apap.ti._5.flight_2306165660_be.model.Airline;
import apap.ti._5.flight_2306165660_be.model.Airplane;
import apap.ti._5.flight_2306165660_be.model.Flight;
import apap.ti._5.flight_2306165660_be.repository.AirlineRepository;
import apap.ti._5.flight_2306165660_be.repository.AirplaneRepository;
import apap.ti._5.flight_2306165660_be.repository.FlightRepository;

@Service
public class AirplaneServiceImplementation implements AirplaneService {
    private AirplaneRepository airplaneRepository;
    private AirlineRepository airlineRepository;
    private FlightRepository flightRepository;

    public AirplaneServiceImplementation(
            AirplaneRepository airplaneRepository, 
            AirlineRepository airlineRepository,
            FlightRepository flightRepository
        ) {
        this.airplaneRepository = airplaneRepository;
        this.airlineRepository = airlineRepository;
        this.flightRepository = flightRepository;
    }

    @Override
    public AirplaneResponseDTO createAirplane(AddAirplaneDTO addAirplaneDTO){
        String airplaneId = airplaneIdGenerator(addAirplaneDTO.getAirlineId());

        if(airplaneRepository.existsById(airplaneId)){
            airplaneId = airplaneIdGenerator(addAirplaneDTO.getAirlineId());
        };

        Airline airline = airlineRepository.findById(addAirplaneDTO.getAirlineId()).orElse(null);
        if (airline == null) return null;
        
        Airplane airplane = Airplane.builder()
            .id(airplaneId)
            .airline(airline)
            .model(addAirplaneDTO.getModel())
            .seatCapacity(addAirplaneDTO.getSeatCapacity())
            .manufactureYear(addAirplaneDTO.getManufactureYear())
            .build();
        
        return convertToAirplaneResponseDTO(airplaneRepository.save(airplane));
    }

    @Override
    public AirplaneResponseDTO reviveAirplane(String id) {
        Airplane airplane = airplaneRepository.findById(id).orElse(null);
        if (airplane == null) {
            return AirplaneResponseDTO.builder().message("Failed to revive airplane. Airplane with id " + id + " not found.").build();
        }
        
        airplane = airplane.toBuilder()
            .isDeleted(false)
            .build();
        
        return convertToAirplaneResponseDTO(airplaneRepository.save(airplane));
    }

    @Override
    public List<AirplaneResponseDTO> getAllAirplanes(){
        List<Airplane> allAirplanes = airplaneRepository.findAll();
        
        return allAirplanes.stream()
            .sorted(Comparator.comparing(Airplane::getId))
            .map(this::convertToAirplaneResponseDTO)
            .collect(Collectors.toList());
    }

    @Override
    public List<AirplaneResponseDTO> getActiveAirplanes(){
        List<Airplane> allAirplanes = airplaneRepository.findByIsDeleted(false);
        
        return allAirplanes.stream()
            .sorted(Comparator.comparing(Airplane::getId))
            .map(this::convertToAirplaneResponseDTO)
            .collect(Collectors.toList());
    }

    @Override
    public AirplaneResponseDTO getAirplane(String id){
        return convertToAirplaneResponseDTO(airplaneRepository.findById(id).orElse(null));
    }

    @Override
    public AirplaneResponseDTO updateAirplane(UpdateAirplaneDTO updateAirplaneDTO){
        Airplane airplane = airplaneRepository.findById(updateAirplaneDTO.getId()).orElse(null);
        Airline airline = airlineRepository.findById(updateAirplaneDTO.getAirlineId()).orElse(null);

        if (airplane == null || airline == null) {
            return null;
        }

        airplane = airplane.toBuilder()
            .id(updateAirplaneDTO.getId())
            .airline(airline)
            .model(updateAirplaneDTO.getModel())
            .seatCapacity(updateAirplaneDTO.getSeatCapacity())
            .manufactureYear(updateAirplaneDTO.getManufactureYear())
            .build();
        
        return convertToAirplaneResponseDTO(airplaneRepository.save(airplane));
    }

    @Override
    public AirplaneResponseDTO deleteAirplane(String id){
        Airplane airplane = airplaneRepository.findById(id).orElse(null);
        List<Flight> flights = flightRepository.findByAirplane_Id(airplane.getId());
        
        String message = "Failed to delete airplane.\n";
        boolean inUse = false;

        if (airplane == null || airplane.isDeleted()) {
            message = "Airplane with ID " + id + " does not exists/already deleted.";
            return AirplaneResponseDTO.builder().message(message).build();
        }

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

        flightRepository.deleteAll(flights);
        airplaneRepository.delete(airplane);

        return convertToAirplaneResponseDTO(airplane, "Airplane deleted successfully");
    }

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
