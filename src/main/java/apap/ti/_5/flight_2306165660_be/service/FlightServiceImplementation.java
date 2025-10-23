package apap.ti._5.flight_2306165660_be.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import apap.ti._5.flight_2306165660_be.dto.request.flight.AddFlightDTO;
import apap.ti._5.flight_2306165660_be.dto.request.flight.UpdateFlightDTO;
import apap.ti._5.flight_2306165660_be.dto.response.FlightResponseDTO;
import apap.ti._5.flight_2306165660_be.model.Airline;
import apap.ti._5.flight_2306165660_be.model.Airplane;
import apap.ti._5.flight_2306165660_be.model.Flight;
import apap.ti._5.flight_2306165660_be.repository.AirlineRepository;
import apap.ti._5.flight_2306165660_be.repository.AirplaneRepository;
import apap.ti._5.flight_2306165660_be.repository.FlightRepository;

@Service
public class FlightServiceImplementation implements FlightService {
    private FlightRepository flightRepository;
    private AirlineRepository airlineRepository;
    private AirplaneRepository airplaneRepository;

    public FlightServiceImplementation(FlightRepository flightRepository, AirlineRepository airlineRepository, AirplaneRepository airplaneRepository) {
        this.flightRepository = flightRepository;
        this.airlineRepository = airlineRepository;
        this.airplaneRepository = airplaneRepository;
    }

    @Override
    public FlightResponseDTO createFlight(AddFlightDTO addFlightDTO){
        Airline airline = airlineRepository.findById(addFlightDTO.getAirlineId()).orElse(null);
        Airplane airplane = airplaneRepository.findById(addFlightDTO.getAirplaneId()).orElse(null);

        if (airline == null || airplane == null) {
            return null;
        }

        List<Flight> flights = flightRepository.findByIdStartingWith(addFlightDTO.getAirplaneId());

        int maxNumber = flights.stream()
            .mapToInt(flight -> Integer.parseInt(flight.getId().split("-")[2]))
            .max()
            .orElse(0);

        String newFlightCode = String.format(addFlightDTO.getAirplaneId()+"-%03d", maxNumber + 1);

        Flight flight = Flight.builder()
            .id(newFlightCode)
            .airline(airline)
            .airplane(airplane)
            .originAirportCode(addFlightDTO.getOriginAirportCode())
            .destinationAirportCode(addFlightDTO.getDestinationAirportCode())
            .departureTime(addFlightDTO.getDepartureTime())
            .arrivalTime(addFlightDTO.getArrivalTime())
            .terminal(addFlightDTO.getTerminal())
            .gate(addFlightDTO.getGate())
            .baggageAllowance(addFlightDTO.getBaggageAllowance())
            .facilities(addFlightDTO.getFacilities())
            .status(addFlightDTO.getStatus())
            .build();
        
        return convertToFlightResponseDTO(flightRepository.save(flight));
    }

    @Override
    public List<FlightResponseDTO> getAllFlights(){
        List<Flight> allFlights = flightRepository.findAll();

        return allFlights.stream()
                .map(flight -> convertToFlightResponseDTO(flight))
                .collect(Collectors.toList());
    }

    @Override
    public FlightResponseDTO getFlight(String id){
        return convertToFlightResponseDTO(flightRepository.findById(id).orElse(null));
    }

    @Override
    public FlightResponseDTO updateFlight(UpdateFlightDTO updateFlightDTO){
        Flight flight = flightRepository.findById(updateFlightDTO.getId()).orElse(null);
        Airline airline = airlineRepository.findById(updateFlightDTO.getAirlineId()).orElse(null);
        Airplane airplane = airplaneRepository.findById(updateFlightDTO.getAirplaneId()).orElse(null);

        if (flight == null || airline == null || airplane == null) {
            return null;
        }

        flight = flight.toBuilder()
            .id(updateFlightDTO.getId())
            .airline(airline)
            .airplane(airplane)
            .originAirportCode(updateFlightDTO.getOriginAirportCode())
            .destinationAirportCode(updateFlightDTO.getDestinationAirportCode())
            .departureTime(updateFlightDTO.getDepartureTime())
            .arrivalTime(updateFlightDTO.getArrivalTime())
            .terminal(updateFlightDTO.getTerminal())
            .gate(updateFlightDTO.getGate())
            .baggageAllowance(updateFlightDTO.getBaggageAllowance())
            .facilities(updateFlightDTO.getFacilities())
            .status(updateFlightDTO.getStatus())
            .build();
        
        return convertToFlightResponseDTO(flightRepository.save(flight));
    }

    @Override
    public FlightResponseDTO deleteFlight(String id){
        Flight flight = flightRepository.findById(id).orElse(null);

        if (flight == null) {
            return null;
        }

        flightRepository.delete(flight);

        return convertToFlightResponseDTO(flight);
    }

    private FlightResponseDTO convertToFlightResponseDTO(Flight flight) {
        if (flight == null) {
            return null;
        }

        int status = flight.getStatus();
        String statusInString;

        switch (status) {
            case 1:
                statusInString = "Scheduled";
                break;
            case 2:
                statusInString = "In Flight";
                break;
            case 3:
                statusInString = "Finished";
                break;
            case 4:
                statusInString = "Delayed";
                break;
            case 5:
                statusInString = "Cancelled";
                break;
            default:
                statusInString = "Undefined";
                break;
        }

        return FlightResponseDTO.builder()
            .id(flight.getId())
            .airlineId(flight.getAirline().getId())
            .airplaneId(flight.getAirplane().getId())
            .originAirportCode(flight.getOriginAirportCode())
            .destinationAirportCode(flight.getDestinationAirportCode())
            .departureTime(flight.getDepartureTime())
            .arrivalTime(flight.getArrivalTime())
            .terminal(flight.getTerminal())
            .gate(flight.getGate())
            .baggageAllowance(flight.getBaggageAllowance())
            .facilities(flight.getFacilities())
            .status(statusInString)
            .classes(flight.getClasses())
            .createdAt(flight.getCreatedAt())
            .updatedAt(flight.getUpdatedAt())
            .build();
    }
}
