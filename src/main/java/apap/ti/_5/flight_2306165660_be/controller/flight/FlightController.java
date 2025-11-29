package apap.ti._5.flight_2306165660_be.controller.flight;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.*;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import apap.ti._5.flight_2306165660_be.dto.flight.helper.AirportDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.request.flight.AddFlightDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.request.flight.UpdateFlightDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.response.BaseResponseDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.response.FlightResponseDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.response.FlightScheduleReminderDTO;
import apap.ti._5.flight_2306165660_be.service.flight.FlightService;

import java.io.IOException;
import java.net.URI;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@RestController
@AllArgsConstructor
@RequestMapping("/api/flights")
public class FlightController {
    private FlightService flightService;

    /**
     * Retrieve all flights data based on given parameters.
     *
     * @param originAirport (optional) - filter by origin airport code
     * @param destinationAirport (optional) - filter by destination airport code
     * @param airline (optional) - filter by airline name or id
     * @param status (optional) - filter by flight status
     * @param isInactive (optional) - filter by deleted status
     * @param keyword (optional) - filter by keyword
     * @return ResponseEntity containing BaseResponseDTO with list of FlightResponseDTO
     */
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

    /**
     * Retrieve a flight by its ID.
     * 
     * @param id The ID of the flight to be retrieved.
     * @return ResponseEntity containing BaseResponseDTO with FlightResponseDTO. 
     * If the flight is not found, return NOT_FOUND (404) status.
     * If the flight is inactive, return BAD_REQUEST (400) status.
     */
    @GetMapping("/{id}")
    public ResponseEntity<BaseResponseDTO<FlightResponseDTO>> getFlightsById(@PathVariable String id) {
        var baseResponseDTO = new BaseResponseDTO<FlightResponseDTO>();

        FlightResponseDTO flight = flightService.getFlight(id);
        if (flight.getFlightNumber() == null) {
            baseResponseDTO.setStatus(HttpStatus.NOT_FOUND.value());
            baseResponseDTO.setMessage(flight.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.NOT_FOUND);
        }

        if (flight.isInactive()) {
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage("Flight selected is inactive, detailed info can not be displayed.");
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }

        baseResponseDTO.setStatus(HttpStatus.OK.value());
        baseResponseDTO.setData(flight);
        baseResponseDTO.setMessage(flight.getMessage());
        baseResponseDTO.setTimestamp(new Date());
        return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
    }    

    /**
     * Retrieve all active airports data.
     * 
     * @return ResponseEntity containing BaseResponseDTO with list of AirportResponseDTO
     */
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

    /**
     * Retrieve an airport by its ID.
     * 
     * @param id The ID of the airport to be retrieved.
     * @return ResponseEntity containing BaseResponseDTO with AirportResponseDTO.
     * If the airport is not found, return NOT_FOUND (404) status.
     */
    @GetMapping("/airports/{airportId}")
    public ResponseEntity<BaseResponseDTO<AirportDTO>> getAirport(@PathVariable String id){
        var baseResponseDTO = new BaseResponseDTO<AirportDTO>();

        BaseResponseDTO<List<AirportDTO>> baseResponseAirports = getAllAirports().getBody();

        if (baseResponseAirports == null) {
            baseResponseDTO.setStatus(HttpStatus.NOT_FOUND.value());
            baseResponseDTO.setMessage("Airports data not found");
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.NOT_FOUND);
        }
        
        List<AirportDTO> airports = baseResponseAirports.getData().stream()
                        .filter(airport -> airport.getCode().equals(id))
                        .toList();

        baseResponseDTO.setStatus(HttpStatus.OK.value());
        baseResponseDTO.setData(airports.get(0));
        baseResponseDTO.setTimestamp(new Date());
        return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
    }

    /**
     * Create a new flight.
     * 
     * @param addFlightDTO The new flight data.
     * @param bindingResult The validation result of the request.
     * @return ResponseEntity containing BaseResponseDTO with FlightResponseDTO
     */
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


    /**
     * Update a flight.
     * 
     * @param id The ID of the flight to be updated.
     * @param updateFlightDTO The updated flight data.
     * @param bindingResult The binding result of the updated flight data.
     * @return ResponseEntity containing BaseResponseDTO with FlightResponseDTO.
     * If the flight is not found, return NOT_FOUND (404) status.
     */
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

    /**
     * Delete a flight.
     * 
     * @param id The ID of the flight to be deleted.
     * @return ResponseEntity containing BaseResponseDTO with FlightResponseDTO.
     * If the flight is not found, return NOT_FOUND (404) status.
     */
    @DeleteMapping("/{id}/delete")
    public ResponseEntity<BaseResponseDTO<FlightResponseDTO>> deleteFlight(
        @PathVariable String id) {
        
        var baseResponseDTO = new BaseResponseDTO<FlightResponseDTO>();

        try {
            FlightResponseDTO flight = flightService.deleteFlight(id);

            if (flight.getFlightNumber() == null) {
                baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
                baseResponseDTO.setMessage(flight.getMessage());
                baseResponseDTO.setTimestamp(new Date());
                return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
            }

            baseResponseDTO.setStatus(HttpStatus.OK.value());
            baseResponseDTO.setData(flight);
            baseResponseDTO.setMessage("Flight cancelled successfully");
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);

        } catch (Exception ex) {
            baseResponseDTO.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            baseResponseDTO.setMessage("Error in server: " + ex.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Retrieve upcoming flights based on given interval and customer ID.
     *
     * @param interval Interval in hours for which upcoming flights are retrieved.
     * @param customerId ID of the customer for which upcoming flights are retrieved. If not provided, retrieve upcoming flights for all customers.
     * @return ResponseEntity containing BaseResponseDTO with data containing list of FlightScheduleReminderDTO. If no flights are found, return OK (200) status with message "No upcoming flights found."
     */
    @GetMapping("/reminder")
    public ResponseEntity<BaseResponseDTO<List<FlightScheduleReminderDTO>>> getFlightReminder(
        @RequestParam(required = true) Integer interval,
        @RequestParam(required = false) UUID customerId
    ) {
        var baseResponseDTO = new BaseResponseDTO<List<FlightScheduleReminderDTO>>();
        List<FlightScheduleReminderDTO> reminder = flightService.getFlightReminder(interval, customerId);

        if (reminder.size() == 0) {
            baseResponseDTO.setStatus(HttpStatus.OK.value());
            baseResponseDTO.setMessage("No upcoming flights found.");
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
        }

        baseResponseDTO.setStatus(HttpStatus.OK.value());
        baseResponseDTO.setMessage("Upcoming flights retrieved successfully.");
        baseResponseDTO.setTimestamp(new Date());
        baseResponseDTO.setData(reminder);
        return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
    }

}
