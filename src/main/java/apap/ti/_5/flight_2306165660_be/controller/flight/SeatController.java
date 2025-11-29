package apap.ti._5.flight_2306165660_be.controller.flight;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.*;

import apap.ti._5.flight_2306165660_be.dto.flight.request.seat.AddSeatDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.request.seat.UpdateSeatDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.response.BaseResponseDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.response.SeatResponseDTO;
import apap.ti._5.flight_2306165660_be.service.flight.SeatService;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("/api/seat")
public class SeatController {
    private SeatService seatService;

    /**
     * Retrieves a list of seats for a given flight ID.
     * 
     * @param flightId The ID of the flight to retrieve seats for.
     * @param isActive (optional) - filter by seat active status (true/false).
     * @return ResponseEntity containing BaseResponseDTO with list of SeatResponseDTO.
     * If the flightId is invalid, return BAD_REQUEST (400) status.
     * If the flight is not found, return NOT_FOUND (404) status.
     */
    @GetMapping("/{flightId}")
    public ResponseEntity<BaseResponseDTO<List<SeatResponseDTO>>> getSeatsAtFlight(
            @PathVariable String flightId,
            @RequestParam(required = false) String isActive
    ) {
        var baseResponseDTO = new BaseResponseDTO<List<SeatResponseDTO>>();
        List<SeatResponseDTO> seats;

        if (isActive != null) {
            if (isActive.equals("true")) {
                seats = seatService.getSeatsAtFlight(flightId, "true");
            } else {
                seats = seatService.getSeatsAtFlight(flightId, "false");
            }
        } else {
            seats = seatService.getSeatsAtFlight(flightId, "false");
        }

        seats = new ArrayList<>(seats);
        seats.sort(Comparator.comparing(SeatResponseDTO::getId));

        baseResponseDTO.setStatus(HttpStatus.OK.value());
        baseResponseDTO.setData(seats);
        baseResponseDTO.setMessage("Seats data retrieved successfully");
        baseResponseDTO.setTimestamp(new Date());

        return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
    }

    /**
     * Create a new seat given the AddSeatDTO.
     * 
     * @param addSeatDTO The AddSeatDTO containing the class flight ID and passenger ID.
     * @param bindingResult The binding result containing any errors.
     * @return ResponseEntity containing BaseResponseDTO with SeatResponseDTO.
     * If the AddSeatDTO is invalid, return BAD_REQUEST (400) status.
     * If the class flight is not found, return NOT_FOUND (404) status.
     * If the seat is successfully created, return CREATED (201) status.
     */
    @PostMapping("/create")
    public ResponseEntity<BaseResponseDTO<SeatResponseDTO>> createSeat(
        @Valid @RequestBody AddSeatDTO addSeatDTO,
        BindingResult bindingResult) {
        
        var baseResponseDTO = new BaseResponseDTO<SeatResponseDTO>();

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

        SeatResponseDTO seat = seatService.createSeat(addSeatDTO);

        if (seat.getId() == null) {
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(seat.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }

        baseResponseDTO.setStatus(HttpStatus.CREATED.value());
        baseResponseDTO.setData(seat);
        baseResponseDTO.setMessage(seat.getMessage());
        baseResponseDTO.setTimestamp(new Date());
        return new ResponseEntity<>(baseResponseDTO, HttpStatus.CREATED);
    }

    /**
     * Update a seat.
     * 
     * If the request body contains errors, return BAD_REQUEST (400) status.
     * If the seat with the given id is not found, return NOT_FOUND (404) status.
     * If the seat is successfully updated, return OK (200) status.
     */
    @PutMapping("/update")
    public ResponseEntity<BaseResponseDTO<SeatResponseDTO>> updateSeat(
        @Valid @RequestBody UpdateSeatDTO updateSeatDTO,
        BindingResult bindingResult) {
        
        var baseResponseDTO = new BaseResponseDTO<SeatResponseDTO>();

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

        SeatResponseDTO seat = seatService.updateSeat(updateSeatDTO);

        if (seat.getId() == null) {
            if (seat.getMessage().contains("Seat with id")) {
                baseResponseDTO.setStatus(HttpStatus.NOT_FOUND.value());
                baseResponseDTO.setMessage(seat.getMessage());
                baseResponseDTO.setTimestamp(new Date());
                return new ResponseEntity<>(baseResponseDTO, HttpStatus.NOT_FOUND);
            } else {
                baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
                baseResponseDTO.setMessage(seat.getMessage());
                baseResponseDTO.setTimestamp(new Date());
                return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
            }
        }

        baseResponseDTO.setStatus(HttpStatus.CREATED.value());
        baseResponseDTO.setData(seat);
        baseResponseDTO.setMessage(seat.getMessage());
        baseResponseDTO.setTimestamp(new Date());
        return new ResponseEntity<>(baseResponseDTO, HttpStatus.CREATED);
    }

    /**
     * Delete a seat.
     * 
     * If the seat with the given id is not found, return NOT_FOUND (404) status.
     * If the seat is successfully deleted, return OK (200) status.
     * If there is an error in the server, return INTERNAL_SERVER_ERROR (500) status.
     */
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<BaseResponseDTO<SeatResponseDTO>> deleteSeat(
        @PathVariable int id) {
        
        var baseResponseDTO = new BaseResponseDTO<SeatResponseDTO>();

        try {
            SeatResponseDTO seat = seatService.deleteSeat(id);

            if (seat.getId() == null) {
                baseResponseDTO.setStatus(HttpStatus.NOT_FOUND.value());
                baseResponseDTO.setMessage(seat.getMessage());
                baseResponseDTO.setTimestamp(new Date());
                return new ResponseEntity<>(baseResponseDTO, HttpStatus.NOT_FOUND);
            }

            baseResponseDTO.setStatus(HttpStatus.OK.value());
            baseResponseDTO.setData(seat);
            baseResponseDTO.setMessage(seat.getMessage());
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
