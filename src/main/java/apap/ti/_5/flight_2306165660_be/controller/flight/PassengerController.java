package apap.ti._5.flight_2306165660_be.controller.flight;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.*;

import apap.ti._5.flight_2306165660_be.dto.flight.request.passenger.AddPassangerDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.request.passenger.UpdatePassengerDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.response.BaseResponseDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.response.PassengerResponseDTO;
import apap.ti._5.flight_2306165660_be.service.flight.PassengerService;

import java.util.Date;
import java.util.List;
import java.util.UUID;

@RestController
@AllArgsConstructor
@RequestMapping("/api/passenger")
public class PassengerController {

    private PassengerService passengerService;

    /**
     * Retrieve all passengers data.
     * 
     * @return ResponseEntity containing BaseResponseDTO with List of PassengerResponseDTO
     */
    @GetMapping("/all")
    public ResponseEntity<BaseResponseDTO<List<PassengerResponseDTO>>> getAllPassengers() {
        var baseResponseDTO = new BaseResponseDTO<List<PassengerResponseDTO>>();

        List<PassengerResponseDTO> passenger = passengerService.getAllPassengers();

        baseResponseDTO.setStatus(HttpStatus.OK.value());
        baseResponseDTO.setData(passenger);
        baseResponseDTO.setMessage("Passengers data retrieved successfully");
        baseResponseDTO.setTimestamp(new Date());
        return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
    }

    /**
     * Create a new passenger
     * 
     * @param addPassengerDTO passenger data to be created
     * @param bindingResult validation result of passenger data
     * @return ResponseEntity containing BaseResponseDTO with PassengerResponseDTO
     * 
     * If the passenger data is invalid, return ResponseEntity with BaseResponseDTO containing error messages
     * If the passenger data is valid, return ResponseEntity with BaseResponseDTO containing PassengerResponseDTO with id, full name, birth date, gender, passport id, and timestamp
     */
    @PostMapping("/create")
    public ResponseEntity<BaseResponseDTO<PassengerResponseDTO>> createPassenger(
        @Valid @RequestBody AddPassangerDTO addPassengerDTO,
        BindingResult bindingResult) {
        
        var baseResponseDTO = new BaseResponseDTO<PassengerResponseDTO>();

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

        PassengerResponseDTO passenger = passengerService.createPassenger(addPassengerDTO);

        if (passenger.getId() == null) {
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(passenger.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }

        baseResponseDTO.setStatus(HttpStatus.CREATED.value());
        baseResponseDTO.setData(passenger);
        baseResponseDTO.setMessage(passenger.getMessage());
        baseResponseDTO.setTimestamp(new Date());
        return new ResponseEntity<>(baseResponseDTO, HttpStatus.CREATED);
    }


    /**
     * Update a passenger
     * 
     * @param updatePassengerDTO passenger data to be updated
     * @param bindingResult validation result of passenger data
     * @return ResponseEntity containing BaseResponseDTO with PassengerResponseDTO
     * 
     * If the passenger data is invalid, return ResponseEntity with BaseResponseDTO containing error messages
     * If the passenger data is valid, return ResponseEntity with BaseResponseDTO containing PassengerResponseDTO with id, full name, birth date, gender, passport id, and timestamp
     */
    @PutMapping("/update")
    public ResponseEntity<BaseResponseDTO<PassengerResponseDTO>> updatePassenger(
        @Valid @RequestBody UpdatePassengerDTO updatePassengerDTO,
        BindingResult bindingResult) {
        
        var baseResponseDTO = new BaseResponseDTO<PassengerResponseDTO>();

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

        PassengerResponseDTO passenger = passengerService.updatePassenger(updatePassengerDTO);

        if (passenger.getId() == null) {
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(passenger.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }

        baseResponseDTO.setStatus(HttpStatus.CREATED.value());
        baseResponseDTO.setData(passenger);
        baseResponseDTO.setMessage(passenger.getMessage());
        baseResponseDTO.setTimestamp(new Date());
        return new ResponseEntity<>(baseResponseDTO, HttpStatus.CREATED);
    }

    /**
     * Delete a passenger by ID.
     * 
     * If the passenger with the given id is not found, return ResponseEntity with BaseResponseDTO containing error messages
     * If the passenger with the given id is found, return ResponseEntity with BaseResponseDTO containing PassengerResponseDTO with id, full name, birth date, gender, passport id, and timestamp
     */
    @DeleteMapping("/{id}/delete")
    public ResponseEntity<BaseResponseDTO<PassengerResponseDTO>> deletePassenger(
        @PathVariable UUID id) {
        
        var baseResponseDTO = new BaseResponseDTO<PassengerResponseDTO>();

        try {
            PassengerResponseDTO passenger = passengerService.deletePassenger(id);
            if (passenger.getId() == null) {
                baseResponseDTO.setStatus(HttpStatus.NOT_FOUND.value());
                baseResponseDTO.setMessage(passenger.getMessage());
                baseResponseDTO.setTimestamp(new Date());
                return new ResponseEntity<>(baseResponseDTO, HttpStatus.NOT_FOUND);
            } else if (passenger.getMessage().contains("deleted successfully")) {
                baseResponseDTO.setStatus(HttpStatus.OK.value());
                baseResponseDTO.setMessage(passenger.getMessage());
                baseResponseDTO.setTimestamp(new Date());
                return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
            } else {
                baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
                baseResponseDTO.setMessage(passenger.getMessage());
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
