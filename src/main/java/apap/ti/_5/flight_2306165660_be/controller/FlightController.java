package apap.ti._5.flight_2306165660_be.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.*;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import apap.ti._5.flight_2306165660_be.dto.helper.AirportDTO;
import apap.ti._5.flight_2306165660_be.dto.request.flight.AddFlightDTO;
import apap.ti._5.flight_2306165660_be.dto.request.flight.UpdateFlightDTO;
import apap.ti._5.flight_2306165660_be.dto.response.FlightResponseDTO;
import apap.ti._5.flight_2306165660_be.dto.response.BaseResponseDTO;
import apap.ti._5.flight_2306165660_be.service.AirlineService;
import apap.ti._5.flight_2306165660_be.service.AirplaneService;
import apap.ti._5.flight_2306165660_be.service.FlightService;

import java.io.IOException;
import java.net.URI;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;


@RestController
@RequestMapping("/api/flights")
public class FlightController {
    private FlightService flightService;
    private AirlineService airlineService;
    private AirplaneService airplaneService;

    public FlightController(FlightService flightService, AirlineService airlineService, AirplaneService airplaneService) {
        this.flightService = flightService;
        this.airlineService = airlineService;
        this.airplaneService = airplaneService;
    }

    @GetMapping("/all")
    public ResponseEntity<BaseResponseDTO<List<FlightResponseDTO>>> getAllFlights(
        @RequestParam(required = false) String originAirport,
        @RequestParam(required = false) String destinationAirport,
        @RequestParam(required = false) String airline,
        @RequestParam(required = false) String status,
        @RequestParam(required = false) String isInactive,
        @RequestParam(required = false) String keyword
    ) {
        var baseResponseDTO = new BaseResponseDTO<List<FlightResponseDTO>>();

        List<FlightResponseDTO> flights = flightService.getAllFlights(
            originAirport, destinationAirport, airline, status, isInactive, keyword
        );

        baseResponseDTO.setStatus(HttpStatus.OK.value());
        baseResponseDTO.setData(flights);
        baseResponseDTO.setMessage("Flights data retrieved successfully");
        baseResponseDTO.setTimestamp(new Date());
        return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<BaseResponseDTO<FlightResponseDTO>> getFlightsById(@PathVariable String id) {
        var baseResponseDTO = new BaseResponseDTO<FlightResponseDTO>();

        FlightResponseDTO flights = flightService.getFlight(id);
        if (flights.getFlightNumber() == null) {
            baseResponseDTO.setStatus(HttpStatus.NOT_FOUND.value());
            baseResponseDTO.setMessage(flights.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.NOT_FOUND);
        }

        baseResponseDTO.setStatus(HttpStatus.OK.value());
        baseResponseDTO.setData(flights);
        baseResponseDTO.setMessage(flights.getMessage());
        baseResponseDTO.setTimestamp(new Date());
        return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
    }    

    @GetMapping("/airports")
    public ResponseEntity<BaseResponseDTO<List<AirportDTO>>> getAllAirports(){
        var baseResponseDTO = new BaseResponseDTO<List<AirportDTO>>();

        // retrieve airports
        List<AirportDTO> airports = new ArrayList<>();

        // fetcj data bandara
        ObjectMapper mapper = new ObjectMapper();
        URI uri = URI.create("https://api.flightstats.com/flex/airports/docs/v1/lts/samples/Airports_response.json");

        try {
            JsonNode root = mapper.readTree(uri.toURL());
            JsonNode airportsNode = root.get("airports");

            // filter hanya airport yang aktif
            List<JsonNode> activeAirports = new ArrayList<>();
            airportsNode.forEach(a -> {
                if (a.get("active").asBoolean()) activeAirports.add(a);
            });

            for (int i = 0; i < activeAirports.size(); i++) {
                JsonNode node = activeAirports.get(i);
                
                if (!node.hasNonNull("iata")) {
                    continue;
                }

                airports.add(
                    AirportDTO.builder()
                        .code(node.get("iata").asText())
                        .name(node.get("name").asText())
                        .city(node.get("city").asText())
                        .country(node.get("countryName").asText())
                        .build()
                );
            }

        } catch (IOException e) {
            e.printStackTrace();
        }

        baseResponseDTO.setStatus(HttpStatus.OK.value());
        baseResponseDTO.setData(airports);
        baseResponseDTO.setTimestamp(new Date());
        return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
    }

    @GetMapping("/airports/{airportId}")
    public ResponseEntity<BaseResponseDTO<AirportDTO>> getAirport(@PathVariable String id){
        var baseResponseDTO = new BaseResponseDTO<AirportDTO>();

        List<AirportDTO> airports = getAllAirports().getBody().getData().stream()
                        .filter(airport -> airport.getCode().equals(id))
                        .toList();

        baseResponseDTO.setStatus(HttpStatus.OK.value());
        baseResponseDTO.setData(airports.get(0));
        baseResponseDTO.setTimestamp(new Date());
        return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
    }

    @PostMapping("/create")
    public ResponseEntity<BaseResponseDTO<FlightResponseDTO>> createFlight(
        @Valid @RequestBody AddFlightDTO addFlightDTO,
        BindingResult bindingResult) {
        
        var baseResponseDTO = new BaseResponseDTO<FlightResponseDTO>();

        if (bindingResult.hasFieldErrors()) {
            StringBuilder errorMessages = new StringBuilder();
            List<FieldError> errors = bindingResult.getFieldErrors();
            for (FieldError error : errors) {
                errorMessages.append(error.getDefaultMessage()).append("; ");
            }

            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(errorMessages.toString());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }

        FlightResponseDTO flight = flightService.createFlight(addFlightDTO);

        if (flight.getFlightNumber() == null) {
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(flight.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }

        baseResponseDTO.setStatus(HttpStatus.CREATED.value());
        baseResponseDTO.setData(flight);
        baseResponseDTO.setMessage("Flight created successfully");
        baseResponseDTO.setTimestamp(new Date());
        return new ResponseEntity<>(baseResponseDTO, HttpStatus.CREATED);
    }


    @PutMapping("/{id}/update")
    public ResponseEntity<BaseResponseDTO<FlightResponseDTO>> updateFlight(
        @PathVariable String id,
        @Valid @RequestBody UpdateFlightDTO updateFlightDTO,
        BindingResult bindingResult) {
        
        var baseResponseDTO = new BaseResponseDTO<FlightResponseDTO>();

        if (bindingResult.hasFieldErrors()) {
            StringBuilder errorMessages = new StringBuilder();
            List<FieldError> errors = bindingResult.getFieldErrors();
            for (FieldError error : errors) {
                errorMessages.append(error.getDefaultMessage()).append("; ");
            }

            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(errorMessages.toString());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }

        FlightResponseDTO flight = flightService.updateFlight(updateFlightDTO);

        if (flight.getFlightNumber() == null) {
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(flight.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }

        baseResponseDTO.setStatus(HttpStatus.CREATED.value());
        baseResponseDTO.setData(flight);
        baseResponseDTO.setMessage("Flight updated successfully");
        baseResponseDTO.setTimestamp(new Date());
        return new ResponseEntity<>(baseResponseDTO, HttpStatus.CREATED);
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<BaseResponseDTO<FlightResponseDTO>> deleteFlight(
        @PathVariable String id) {
        
        var baseResponseDTO = new BaseResponseDTO<FlightResponseDTO>();

        try {
            FlightResponseDTO flight = flightService.deleteFlight(id);

            if (flight.getFlightNumber() == null) {
                baseResponseDTO.setStatus(HttpStatus.NOT_FOUND.value());
                baseResponseDTO.setMessage(flight.getMessage());
                baseResponseDTO.setTimestamp(new Date());
                return new ResponseEntity<>(baseResponseDTO, HttpStatus.NOT_FOUND);
            }

            baseResponseDTO.setStatus(HttpStatus.OK.value());
            baseResponseDTO.setData(flight);
            baseResponseDTO.setMessage("Flight deleted successfully");
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);

        } catch (Exception ex) {
            baseResponseDTO.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            baseResponseDTO.setMessage("Error in server: " + ex.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

}
