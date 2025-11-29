package apap.ti._5.flight_2306165660_be.service.flight;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import apap.ti._5.flight_2306165660_be.dto.flight.request.airline.AddUpdateAirlineDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.response.AirlineResponseDTO;
import apap.ti._5.flight_2306165660_be.model.flight.Airline;
import apap.ti._5.flight_2306165660_be.model.flight.Airplane;
import apap.ti._5.flight_2306165660_be.model.flight.Flight;
import apap.ti._5.flight_2306165660_be.repository.flight.AirlineRepository;
import apap.ti._5.flight_2306165660_be.repository.flight.AirplaneRepository;
import apap.ti._5.flight_2306165660_be.repository.flight.FlightRepository;
import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class AirlineServiceImplementation implements AirlineService {
    private AirlineRepository airlineRepository;
    private FlightRepository flightRepository;
    private AirplaneRepository airplaneRepository;

    /**
     * Create a new airline.
     * 
     * @param addAirlineDTO The new airline data.
     * @return AirlineResponseDTO containing the created airline data.
     */
    @Override
    public AirlineResponseDTO createAirline(AddUpdateAirlineDTO addAirlineDTO) {

        String airlineId = addAirlineDTO.getId();

        if (airlineId == null)
            return null;

        if (airlineRepository.existsById(airlineId)) return null;
        
        Airline airline = Airline.builder()
            .id(airlineId)
            .name(addAirlineDTO.getName())
            .country(addAirlineDTO.getCountry())
            .build();
        
        if(airline == null) 
            return null;

        return convertToAirlineResponseDTO(airlineRepository.save(airline));
    }

    /**
     * Retrieve all airlines data.
     * 
     * @return List of AirlineResponseDTO containing all airlines data.
     */
    @Override
    public List<AirlineResponseDTO> getAllAirlines() {
        List<Airline> allAirlines = airlineRepository.findAll();

        return allAirlines.stream()
                .map(airline -> convertToAirlineResponseDTO(airline))
                .collect(Collectors.toList());
    }

    /**
     * Retrieve all active airlines data.
     * 
     * @return List of AirlineResponseDTO containing all active airlines data.
     */
    @Override
    public List<AirlineResponseDTO> getActiveAirlines() {
        List<Airline> allAirlines = airlineRepository.findByIsDeleted(false);

        return allAirlines.stream()
                .map(airline -> convertToAirlineResponseDTO(airline))
                .collect(Collectors.toList());
    }

    /**
     * Retrieve an airline data by its id.
     * 
     * @param id The id of the airline to be retrieved.
     * @return AirlineResponseDTO containing the retrieved airline data if found, null otherwise.
     */
    @Override
    public AirlineResponseDTO getAirline(String id) {
        if (id == null)
            return null;

        return convertToAirlineResponseDTO(airlineRepository.findById(id).orElse(null));
    }

    /**
     * Update an existing airline.
     * 
     * @param updateAirlineDTO The updated airline data.
     * @return AirlineResponseDTO containing the updated airline data if found, null otherwise.
     */
    @Override
    public AirlineResponseDTO updateAirline(AddUpdateAirlineDTO updateAirlineDTO) {
        String airlineId = updateAirlineDTO.getId();

        if (airlineId == null)
            return null;

        Airline airline = airlineRepository.findById(airlineId).orElse(null);

        if (airline == null) {
            return null;
        }

        airline = airline.toBuilder()
            .id(airlineId)
            .name(updateAirlineDTO.getName())
            .country(updateAirlineDTO.getCountry())
            .build();

        if (airline == null) {
            return null;
        }

        return convertToAirlineResponseDTO(airlineRepository.save(airline));
    }

    /**
     * Delete an airline.
     * 
     * @param id The id of the airline to be deleted.
     * @return AirlineResponseDTO containing the deleted airline data if found, null otherwise.
     */
    @Override
    public AirlineResponseDTO deleteAirline(String id) {
        if (id == null)
            return null;

        Airline airline = airlineRepository.findById(id).orElse(null);

        if (airline == null) {
            return null;
        }

        // menghapus flight
        List<Flight> flights = airline.getFlights();
        
        if (flights != null && !flights.isEmpty()) {
            for (Flight flight : flights) {
                flight.setDeleted(true);
                flight.setStatus(5); 
            }
            flightRepository.saveAll(flights);
        }

        //  pesawat dianggap Inactive (isDeleted = TRUE)
        List<Airplane> airplanes = airline.getAirplanes();

        if (airplanes != null && !airplanes.isEmpty()) {
            for (Airplane airplane : airplanes) {
                airplane.setDeleted(true);
            }
            airplaneRepository.saveAll(airplanes);
        }

        airline.setDeleted(true);
        airlineRepository.save(airline);

        return convertToAirlineResponseDTO(airline);
    }
    
    /**
     * Converts an Airline object to an AirlineResponseDTO.
     * 
     * @param airline The Airline object to be converted.
     * @return An AirlineResponseDTO containing the converted data if not null, null otherwise.
     */
    private AirlineResponseDTO convertToAirlineResponseDTO(Airline airline) {
        if (airline == null) {
            return null;
        }

        return AirlineResponseDTO.builder()
            .id(airline.getId())
            .name(airline.getName())
            .country(airline.getCountry())
            .createdAt(airline.getCreatedAt())
            .updatedAt(airline.getUpdatedAt())
            .build();
    }
}
