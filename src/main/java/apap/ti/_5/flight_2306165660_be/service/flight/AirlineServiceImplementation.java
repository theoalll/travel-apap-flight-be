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

    @Override
    public AirlineResponseDTO createAirline(AddUpdateAirlineDTO addAirlineDTO) {
        if (airlineRepository.existsById(addAirlineDTO.getId())) return null;
        
        Airline airline = Airline.builder()
            .id(addAirlineDTO.getId())
            .name(addAirlineDTO.getName())
            .country(addAirlineDTO.getCountry())
            .build();
        
        return convertToAirlineResponseDTO(airlineRepository.save(airline));
    }

    @Override
    public List<AirlineResponseDTO> getAllAirlines() {
        List<Airline> allAirlines = airlineRepository.findAll();

        return allAirlines.stream()
                .map(airline -> convertToAirlineResponseDTO(airline))
                .collect(Collectors.toList());
    }

    @Override
    public List<AirlineResponseDTO> getActiveAirlines() {
        List<Airline> allAirlines = airlineRepository.findByIsDeleted(false);

        return allAirlines.stream()
                .map(airline -> convertToAirlineResponseDTO(airline))
                .collect(Collectors.toList());
    }

    @Override
    public AirlineResponseDTO getAirline(String id) {
        return convertToAirlineResponseDTO(airlineRepository.findById(id).orElse(null));
    }

    @Override
    public AirlineResponseDTO updateAirline(AddUpdateAirlineDTO updateAirlineDTO) {
        Airline airline = airlineRepository.findById(updateAirlineDTO.getId()).orElse(null);

        if (airline == null) {
            return null;
        }

        airline = airline.toBuilder()
            .id(updateAirlineDTO.getId())
            .name(updateAirlineDTO.getName())
            .country(updateAirlineDTO.getCountry())
            .build();
        
        return convertToAirlineResponseDTO(airlineRepository.save(airline));
    }

@Override
    public AirlineResponseDTO deleteAirline(String id) {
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
