package apap.ti._5.flight_2306165660_be.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.*;

import apap.ti._5.flight_2306165660_be.dto.request.airplane.AddAirplaneDTO;
import apap.ti._5.flight_2306165660_be.dto.request.airplane.UpdateAirplaneDTO;
import apap.ti._5.flight_2306165660_be.dto.response.AirlineResponseDTO;
import apap.ti._5.flight_2306165660_be.dto.response.AirplaneResponseDTO;
import apap.ti._5.flight_2306165660_be.dto.response.BaseResponseDTO;
import apap.ti._5.flight_2306165660_be.dto.response.FlightResponseDTO;
import apap.ti._5.flight_2306165660_be.service.AirlineService;
import apap.ti._5.flight_2306165660_be.service.AirplaneService;
import apap.ti._5.flight_2306165660_be.service.FlightService;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/airplanes")
public class AirplaneController {

    private AirlineService airlineService;
    private AirplaneService airplaneService;
    private FlightService flightService;

    public AirplaneController(
            AirplaneService airplaneService, 
            AirlineService airlineService,
            FlightService flightService
        ) {
        this.airplaneService = airplaneService;
        this.airlineService = airlineService;
        this.flightService = flightService;
    }

    @GetMapping("/all")
    public ResponseEntity<BaseResponseDTO<List<AirplaneResponseDTO>>> getAllAirplanes(
        @RequestParam(required = false) String isActive,
        @RequestParam(required = false) String keyword,
        @RequestParam(required = false) String airline,
        @RequestParam(required = false) String model,
        @RequestParam(required = false) String year
    ) {
        var baseResponseDTO = new BaseResponseDTO<List<AirplaneResponseDTO>>();

        List<AirplaneResponseDTO> airplanes = airplaneService.getAllAirplanes();

        List<AirplaneResponseDTO> filtered = airplanes.stream()
        .filter(a -> {
            if (isActive == null) return true;
            if (isActive.equalsIgnoreCase("y")) return a.getStatus().equalsIgnoreCase("Active");
            if (isActive.equalsIgnoreCase("n")) return a.getStatus().equalsIgnoreCase("Inactive");
            return true;
        })
        .filter(a -> keyword == null ||
            a.getId().toLowerCase().contains(keyword.toLowerCase()) ||
            a.getAirlineId().toLowerCase().contains(keyword.toLowerCase()) ||
            a.getModel().toLowerCase().contains(keyword.toLowerCase())
        )
        .filter(a -> airline == null || a.getAirlineId().equalsIgnoreCase(airline))
        .filter(a -> model == null || a.getModel().equalsIgnoreCase(model))
        .filter(a -> year == null || a.getManufactureYear().equals(Integer.parseInt(year)))
        .collect(Collectors.toList());

        baseResponseDTO.setStatus(HttpStatus.OK.value());
        baseResponseDTO.setData(filtered);
        baseResponseDTO.setMessage("Airplanes data retrieved successfully");
        baseResponseDTO.setTimestamp(new Date());
        return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
    }

    @GetMapping("/create")
    public ResponseEntity<BaseResponseDTO<List<AirlineResponseDTO>>> showCreateAirplane(){
        var baseResponseDTO = new BaseResponseDTO<List<AirlineResponseDTO>>();

        List<AirlineResponseDTO> airlines = airlineService.getAllAirlines();

        baseResponseDTO.setStatus(HttpStatus.OK.value());
        baseResponseDTO.setData(airlines);
        baseResponseDTO.setMessage("Airlines data retrieved successfully");
        baseResponseDTO.setTimestamp(new Date());

        return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
    }

    @PostMapping("/create")
    public ResponseEntity<BaseResponseDTO<AirplaneResponseDTO>> createAirplane(
        @Valid @RequestBody AddAirplaneDTO addAirplaneDTO,
        BindingResult bindingResult) {
        
        var baseResponseDTO = new BaseResponseDTO<AirplaneResponseDTO>();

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

        AirplaneResponseDTO airplane = airplaneService.createAirplane(addAirplaneDTO);

        if (airplane == null) {
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage("Failed to create airplane. Check if airplane ID or airline ID exists.");
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }

        baseResponseDTO.setStatus(HttpStatus.CREATED.value());
        baseResponseDTO.setData(airplane);
        baseResponseDTO.setMessage("Airplane created successfully");
        baseResponseDTO.setTimestamp(new Date());
        return new ResponseEntity<>(baseResponseDTO, HttpStatus.CREATED);
    }


    @PutMapping("/update")
    public ResponseEntity<BaseResponseDTO<AirplaneResponseDTO>> updateAirplane(
        @Valid @RequestBody UpdateAirplaneDTO updateAirplaneDTO,
        BindingResult bindingResult) {
        
        var baseResponseDTO = new BaseResponseDTO<AirplaneResponseDTO>();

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

        AirplaneResponseDTO airplane = airplaneService.updateAirplane(updateAirplaneDTO);

        if (airplane == null) {
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage("Failed to update airplane. Check if airplane ID or airline ID exists.");
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }

        baseResponseDTO.setStatus(HttpStatus.CREATED.value());
        baseResponseDTO.setData(airplane);
        baseResponseDTO.setMessage("Airplane updated successfully");
        baseResponseDTO.setTimestamp(new Date());
        return new ResponseEntity<>(baseResponseDTO, HttpStatus.CREATED);
    }

    @DeleteMapping("/{id}/delete")
    public ResponseEntity<BaseResponseDTO<AirplaneResponseDTO>> deleteAirplane(
        @PathVariable String id) {
        
        var baseResponseDTO = new BaseResponseDTO<AirplaneResponseDTO>();

        try {
            int status = 0;
            String message = "Failed to delete airplane.\n";

            AirplaneResponseDTO airplane = airplaneService.getAirplane(id);
            if (airplane == null || airplane.getStatus().equals("Inactive")) {
                status = HttpStatus.NOT_FOUND.value();
                message += "Airplane with ID " + id + " does not exists.";
            } else {
                List<FlightResponseDTO> flights = flightService.getByAirplane(id);
                boolean inUse = false;
                for (FlightResponseDTO flight:flights) {
                    // System.out.println(flight);
                    // System.out.println("=================");
                    if (flight.getStatus().equals("Scheduled")) {
                        message += "Airplane is still in use for flight " + flight.getId() + " (" + flight.getOriginAirportCode() + " - " + flight.getDestinationAirportCode() + "). Status: Scheduled\n";
                        status = HttpStatus.BAD_REQUEST.value();
                        inUse = true;
                    } else if (flight.getStatus().equals("In Flight")) {
                        message += "Airplane is still in use for flight " + flight.getId() + " (" + flight.getOriginAirportCode() + " - " + flight.getDestinationAirportCode() + "). Status: In flight\n";
                        status = HttpStatus.BAD_REQUEST.value();
                        inUse = true;
                    } else if (flight.getStatus().equals("Delayed")) {
                        message += "Airplane is still in use for flight " + flight.getId() + " (" + flight.getOriginAirportCode() + " - " + flight.getDestinationAirportCode() + "). Status: Delayed\n";
                        status = HttpStatus.BAD_REQUEST.value();
                        inUse = true;
                    }
                }
                if (!inUse){
                    status = HttpStatus.OK.value();
                    message = "Airplane deleted successfully";
                    baseResponseDTO.setData(airplaneService.deleteAirplane(id));
                }
            }

            baseResponseDTO.setStatus(status);
            baseResponseDTO.setMessage(message);
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.NOT_FOUND);
        } catch (Exception ex) {
            baseResponseDTO.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            baseResponseDTO.setMessage("Error in server: " + ex.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

}
