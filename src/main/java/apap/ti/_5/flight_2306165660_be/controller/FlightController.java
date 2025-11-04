package apap.ti._5.flight_2306165660_be.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.*;

import apap.ti._5.flight_2306165660_be.dto.request.flight.AddFlightDTO;
import apap.ti._5.flight_2306165660_be.dto.request.flight.UpdateFlightDTO;
import apap.ti._5.flight_2306165660_be.dto.response.FlightResponseDTO;
import apap.ti._5.flight_2306165660_be.dto.response.BaseResponseDTO;
import apap.ti._5.flight_2306165660_be.service.FlightService;

import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/api/flight")
public class FlightController {
    private FlightService flightService;

    public FlightController(FlightService flightService) {
        this.flightService = flightService;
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

        baseResponseDTO.setStatus(HttpStatus.OK.value());
        baseResponseDTO.setData(flights);
        baseResponseDTO.setMessage("Flights data retrieved successfully");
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

        if (flight == null) {
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage("Failed to create flight. Check if airline ID or airplane ID exists.");
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }

        baseResponseDTO.setStatus(HttpStatus.CREATED.value());
        baseResponseDTO.setData(flight);
        baseResponseDTO.setMessage("Flight created successfully");
        baseResponseDTO.setTimestamp(new Date());
        return new ResponseEntity<>(baseResponseDTO, HttpStatus.CREATED);
    }


    @PutMapping("/update")
    public ResponseEntity<BaseResponseDTO<FlightResponseDTO>> updateFlight(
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

        FlightResponseDTO Flight = flightService.updateFlight(updateFlightDTO);

        if (Flight == null) {
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage("Failed to update flight. Check if flight ID, airline ID, or airplane ID exists.");
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }

        baseResponseDTO.setStatus(HttpStatus.CREATED.value());
        baseResponseDTO.setData(Flight);
        baseResponseDTO.setMessage("Flight updated successfully");
        baseResponseDTO.setTimestamp(new Date());
        return new ResponseEntity<>(baseResponseDTO, HttpStatus.CREATED);
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<BaseResponseDTO<FlightResponseDTO>> deleteFlight(
        @PathVariable String id) {
        
        var baseResponseDTO = new BaseResponseDTO<FlightResponseDTO>();

        try {
            FlightResponseDTO Flight = flightService.deleteFlight(id);

            if (Flight == null) {
                baseResponseDTO.setStatus(HttpStatus.NOT_FOUND.value());
                baseResponseDTO.setMessage("Failed to delete Flight. Flight with ID " + id + " does not exists.");
                baseResponseDTO.setTimestamp(new Date());
                return new ResponseEntity<>(baseResponseDTO, HttpStatus.NOT_FOUND);
            }

            baseResponseDTO.setStatus(HttpStatus.OK.value());
            baseResponseDTO.setData(Flight);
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
