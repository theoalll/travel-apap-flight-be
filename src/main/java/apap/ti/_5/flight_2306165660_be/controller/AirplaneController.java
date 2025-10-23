package apap.ti._5.flight_2306165660_be.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.*;

import apap.ti._5.flight_2306165660_be.dto.request.airplane.AddAirplaneDTO;
import apap.ti._5.flight_2306165660_be.dto.request.airplane.UpdateAirplaneDTO;
import apap.ti._5.flight_2306165660_be.dto.response.AirplaneResponseDTO;
import apap.ti._5.flight_2306165660_be.dto.response.BaseResponseDTO;
import apap.ti._5.flight_2306165660_be.service.AirplaneService;

import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/api/airplane")
public class AirplaneController {
    private AirplaneService airplaneService;

    public AirplaneController(AirplaneService airplaneService) {
        this.airplaneService = airplaneService;
    }

    @GetMapping("")
    public ResponseEntity<BaseResponseDTO<List<AirplaneResponseDTO>>> getAllAirplanes() {
        var baseResponseDTO = new BaseResponseDTO<List<AirplaneResponseDTO>>();

        List<AirplaneResponseDTO> airplanes = airplaneService.getAllAirplanes();

        baseResponseDTO.setStatus(HttpStatus.OK.value());
        baseResponseDTO.setData(airplanes);
        baseResponseDTO.setMessage("Airplanes data retrieved successfully");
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

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<BaseResponseDTO<AirplaneResponseDTO>> deleteAirplane(
        @PathVariable String id) {
        
        var baseResponseDTO = new BaseResponseDTO<AirplaneResponseDTO>();

        try {
            AirplaneResponseDTO airplane = airplaneService.deleteAirplane(id);

            if (airplane == null) {
                baseResponseDTO.setStatus(HttpStatus.NOT_FOUND.value());
                baseResponseDTO.setMessage("Failed to delete airplane. Airplane with ID " + id + " does not exists.");
                baseResponseDTO.setTimestamp(new Date());
                return new ResponseEntity<>(baseResponseDTO, HttpStatus.NOT_FOUND);
            }

            baseResponseDTO.setStatus(HttpStatus.OK.value());
            baseResponseDTO.setData(airplane);
            baseResponseDTO.setMessage("Airplane deleted successfully");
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
