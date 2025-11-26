package apap.ti._5.flight_2306165660_be.controller.flight;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.*;

import apap.ti._5.flight_2306165660_be.dto.flight.request.airplane.AddAirplaneDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.request.airplane.UpdateAirplaneDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.response.AirlineResponseDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.response.AirplaneResponseDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.response.BaseResponseDTO;
import apap.ti._5.flight_2306165660_be.service.flight.AirlineService;
import apap.ti._5.flight_2306165660_be.service.flight.AirplaneService;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/airplanes")
public class AirplaneController {

    private AirlineService airlineService;
    private AirplaneService airplaneService;

    public AirplaneController(
            AirplaneService airplaneService,
            AirlineService airlineService
        ) {
        this.airplaneService = airplaneService;
        this.airlineService = airlineService;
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
            if (isActive == null) return a.getStatus().equalsIgnoreCase("Active");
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
        .filter(a -> model == null || a.getModel().toLowerCase().contains(model.toLowerCase()))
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

    @PutMapping("/revive/{id}")
    public ResponseEntity<BaseResponseDTO<AirplaneResponseDTO>> reviveAirplane(@PathVariable String id) {
        
        var baseResponseDTO = new BaseResponseDTO<AirplaneResponseDTO>();

        AirplaneResponseDTO airplane = airplaneService.reviveAirplane(id);

        if (airplane.getId() == null) {
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(airplane.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }

        baseResponseDTO.setStatus(HttpStatus.CREATED.value());
        baseResponseDTO.setData(airplane);
        baseResponseDTO.setMessage("Airplane revived successfully");
        baseResponseDTO.setTimestamp(new Date());
        return new ResponseEntity<>(baseResponseDTO, HttpStatus.CREATED);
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

        if (airplane.getId() == null) {
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(airplane.getMessage());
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

        if (airplane.getId() == null) {
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(airplane.getMessage());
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

            AirplaneResponseDTO airplane = airplaneService.deleteAirplane(id);
            if (airplane.getId() == null || airplane.getStatus().equals("Inactive")) {
                status = HttpStatus.NOT_FOUND.value();
                baseResponseDTO.setStatus(status);
                baseResponseDTO.setMessage(airplane.getMessage());
                baseResponseDTO.setTimestamp(new Date());
                return new ResponseEntity<>(baseResponseDTO, HttpStatus.NOT_FOUND);
            } else if (airplane.getMessage().equals("Airplane deleted successfully")) {
                status = HttpStatus.OK.value();
                baseResponseDTO.setStatus(status);
                baseResponseDTO.setData(airplane);
                baseResponseDTO.setMessage(airplane.getMessage());
                baseResponseDTO.setTimestamp(new Date());
                return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
            } else {
                status = HttpStatus.BAD_REQUEST.value();
                baseResponseDTO.setStatus(status);
                baseResponseDTO.setMessage(airplane.getMessage());
                baseResponseDTO.setTimestamp(new Date());
                return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
            }

            
        } catch (Exception ex) {
            baseResponseDTO.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            baseResponseDTO.setMessage("Error in server: " + ex.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

}
