package apap.ti._5.flight_2306165660_be.controller.flight;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.*;

import apap.ti._5.flight_2306165660_be.dto.flight.request.airline.AddUpdateAirlineDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.response.AirlineResponseDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.response.BaseResponseDTO;
import apap.ti._5.flight_2306165660_be.service.flight.AirlineService;

import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/api/airline")
@AllArgsConstructor
public class AirlineController {
    private AirlineService airlineService;

    /**
     * Retrieve all active airlines data.
     * 
     * @return ResponseEntity containing BaseResponseDTO with List of AirlineResponseDTO
     */
    @GetMapping("")
    public ResponseEntity<BaseResponseDTO<List<AirlineResponseDTO>>> getAllAirlines() {
        var baseResponseDTO = new BaseResponseDTO<List<AirlineResponseDTO>>();

        List<AirlineResponseDTO> airlines = airlineService.getActiveAirlines();

        baseResponseDTO.setStatus(HttpStatus.OK.value());
        baseResponseDTO.setData(airlines);
        baseResponseDTO.setMessage("Airlines data retrieved successfully");
        baseResponseDTO.setTimestamp(new Date());
        return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
    }

    /**
     * Retrieve all active airlines data.
     * 
     * @return ResponseEntity containing BaseResponseDTO with List of AirlineResponseDTO
     */
    @GetMapping("/active")
    public ResponseEntity<BaseResponseDTO<List<AirlineResponseDTO>>> getActiveAirlines() {
        var baseResponseDTO = new BaseResponseDTO<List<AirlineResponseDTO>>();

        List<AirlineResponseDTO> airlines = airlineService.getActiveAirlines();

        baseResponseDTO.setStatus(HttpStatus.OK.value());
        baseResponseDTO.setData(airlines);
        baseResponseDTO.setMessage("Airlines data retrieved successfully");
        baseResponseDTO.setTimestamp(new Date());
        return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
    }
    

    /**
     * Create a new airline.
     * 
     * @param addAirlineDTO The new airline data.
     * @param bindingResult The validation result of the request.
     * @return ResponseEntity containing BaseResponseDTO with AirlineResponseDTO
     */
    @PostMapping("/create")
    public ResponseEntity<BaseResponseDTO<AirlineResponseDTO>> createAirline(
        @Valid @RequestBody AddUpdateAirlineDTO addAirlineDTO,
        BindingResult bindingResult) {
        
        var baseResponseDTO = new BaseResponseDTO<AirlineResponseDTO>();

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

        AirlineResponseDTO airline = airlineService.createAirline(addAirlineDTO);

        if (airline == null) {
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage("Failed to create airline. Airline with id " + addAirlineDTO.getId() + " already exists.");
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }

        baseResponseDTO.setStatus(HttpStatus.CREATED.value());
        baseResponseDTO.setData(airline);
        baseResponseDTO.setMessage("Airline created successfully");
        baseResponseDTO.setTimestamp(new Date());
        return new ResponseEntity<>(baseResponseDTO, HttpStatus.CREATED);
    }


    /**
     * Update an airline.
     * 
     * @param updateAirlineDTO The updated airline data.
     * @param bindingResult The validation result of the request.
     * @return ResponseEntity containing BaseResponseDTO with AirlineResponseDTO
     */
    @PutMapping("/update")
    public ResponseEntity<BaseResponseDTO<AirlineResponseDTO>> updateAirline(
        @Valid @RequestBody AddUpdateAirlineDTO updateAirlineDTO,
        BindingResult bindingResult) {
        
        var baseResponseDTO = new BaseResponseDTO<AirlineResponseDTO>();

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

        AirlineResponseDTO airline = airlineService.updateAirline(updateAirlineDTO);

        if (airline == null) {
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage("Failed to update airline. Airline with ID " + updateAirlineDTO.getId() + " does not exists.");
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }

        baseResponseDTO.setStatus(HttpStatus.CREATED.value());
        baseResponseDTO.setData(airline);
        baseResponseDTO.setMessage("Airline updated successfully");
        baseResponseDTO.setTimestamp(new Date());
        return new ResponseEntity<>(baseResponseDTO, HttpStatus.CREATED);
    }

    /**
     * Delete an airline.
     * 
     * @param id The ID of the airline to be deleted.
     * @return ResponseEntity containing BaseResponseDTO with AirlineResponseDTO
     */
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<BaseResponseDTO<AirlineResponseDTO>> deleteAirline(
        @PathVariable String id) {
        
        var baseResponseDTO = new BaseResponseDTO<AirlineResponseDTO>();

        try {
            AirlineResponseDTO airline = airlineService.deleteAirline(id);

            if (airline == null) {
                baseResponseDTO.setStatus(HttpStatus.NOT_FOUND.value());
                baseResponseDTO.setMessage("Failed to delete airline. Airline with ID " + id + " does not exists.");
                baseResponseDTO.setTimestamp(new Date());
                return new ResponseEntity<>(baseResponseDTO, HttpStatus.NOT_FOUND);
            }

            baseResponseDTO.setStatus(HttpStatus.OK.value());
            baseResponseDTO.setData(airline);
            baseResponseDTO.setMessage("Airline deleted successfully");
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
