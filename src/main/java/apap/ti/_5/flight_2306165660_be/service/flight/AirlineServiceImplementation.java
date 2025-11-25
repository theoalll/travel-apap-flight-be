package apap.ti._5.flight_2306165660_be.service.flight;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import apap.ti._5.flight_2306165660_be.dto.flight.request.airline.AddUpdateAirlineDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.response.AirlineResponseDTO;
import apap.ti._5.flight_2306165660_be.model.flight.Airline;
import apap.ti._5.flight_2306165660_be.model.flight.Flight;
import apap.ti._5.flight_2306165660_be.repository.flight.AirlineRepository;
import apap.ti._5.flight_2306165660_be.repository.flight.FlightRepository;

@Service
public class AirlineServiceImplementation implements AirlineService {
    private AirlineRepository airlineRepository;
    private FlightRepository flightRepository;

    public AirlineServiceImplementation(AirlineRepository airlineRepository, FlightRepository flightRepository) {
        this.airlineRepository = airlineRepository;
        this.flightRepository = flightRepository;
    }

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
        List<Airline> allAirlines = airlineRepository.findAll();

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

        // hapus smeua flight
        List<Flight> flights = flightRepository.findByAirline_Id(id);

        flightRepository.deleteAll(flights);
        airlineRepository.delete(airline);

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
