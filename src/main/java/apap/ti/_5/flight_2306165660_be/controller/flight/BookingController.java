package apap.ti._5.flight_2306165660_be.controller.flight;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import apap.ti._5.flight_2306165660_be.dto.flight.helper.BookingChartResponseDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.request.booking.AddBookingDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.request.booking.UpdateBookingDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.response.BaseResponseDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.response.BookingResponseDTO;
import apap.ti._5.flight_2306165660_be.service.flight.BookingService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PutMapping;


@RestController
@AllArgsConstructor
@RequestMapping("/api/bookings")
public class BookingController {
    
    private BookingService bookingService;

    /**
     * Retrieve all bookings data.
     * 
     * @param flightNumber (optional) - filter by flight number
     * @param status (optional) - filter by status
     * @param contactEmail (optional) - filter by contact email
     * @param showInactive (optional) - filter by deleted status
     * @param keyword (optional) - filter by keyword
     * @return ResponseEntity of BaseResponseDTO containing list of Booking response DTO
     */
    @GetMapping("")
    public ResponseEntity<BaseResponseDTO<List<BookingResponseDTO>>> getAllBookings(
        @RequestParam(required = false) String flightNumber,
        @RequestParam(required = false) Integer status,
        @RequestParam(required = false) String contactEmail,
        @RequestParam(required = false) String showInactive,
        @RequestParam(required = false) String keyword
    ) {
        var baseResponseDTO = new BaseResponseDTO<List<BookingResponseDTO>>();

        List<BookingResponseDTO> bookings = bookingService.getAllBooking();
        
        List<BookingResponseDTO> filtered = bookings.stream()
        .filter(b -> {
            if (showInactive == null) return (b.isDeleted() == false || b.getStatus() != 3);
            if (showInactive.equalsIgnoreCase("y")) return true;
            if (showInactive.equalsIgnoreCase("n")) return (b.isDeleted() == false || b.getStatus() != 3);
            return true;
        })
        .filter(b -> keyword == null ||
            (b.getId() != null && b.getId().toLowerCase().contains(keyword.toLowerCase())) ||
            (b.getContactEmail() != null && b.getContactEmail().toLowerCase().contains(keyword.toLowerCase())) ||
            (b.getContactPhone() != null && b.getContactPhone().toLowerCase().contains(keyword.toLowerCase()))
        )
        .filter(b -> contactEmail == null ||
            (b.getContactEmail() != null && b.getContactEmail().contains(contactEmail))
        )
        .filter(b -> status == null ||
            b.getStatus() == status
        )
        .filter(b -> flightNumber == null ||
            b.getFlightId().toLowerCase().equals(flightNumber.toLowerCase())
        )
        .collect(Collectors.toList());

        baseResponseDTO.setStatus(HttpStatus.OK.value());
        baseResponseDTO.setData(filtered);
        baseResponseDTO.setMessage("Bookings data retrieved successfully");
        baseResponseDTO.setTimestamp(new Date());
        return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
    }
    
    /**
     * Create a new booking.
     * 
     * @param addBookingDTO - Add booking DTO containing required information for creating a new booking
     * @param bindingResult - Binding result containing validation errors
     * @return ResponseEntity of BaseResponseDTO containing Booking response DTO
     */
    @PostMapping("/create")
    public ResponseEntity<BaseResponseDTO<BookingResponseDTO>> createBooking (@Valid @RequestBody AddBookingDTO addBookingDTO, BindingResult bindingResult) {
        var baseResponseDTO = new BaseResponseDTO<BookingResponseDTO>();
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

        BookingResponseDTO booking = bookingService.createBooking(addBookingDTO);

        if (booking.getId() == null) {
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(booking.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }
        
        baseResponseDTO.setStatus(HttpStatus.CREATED.value());
        baseResponseDTO.setData(booking);
        baseResponseDTO.setMessage(booking.getMessage());
        baseResponseDTO.setTimestamp(new Date());
        return new ResponseEntity<>(baseResponseDTO, HttpStatus.CREATED);
    }

    /**
     * Retrieve a booking by id.
     * 
     * @param id - ID of the booking to be retrieved
     * @return ResponseEntity of BaseResponseDTO containing Booking response DTO
     */
    @GetMapping("/{id}")
    public ResponseEntity<BaseResponseDTO<BookingResponseDTO>> getBooking(@PathVariable String id) {
        var baseResponseDTO = new BaseResponseDTO<BookingResponseDTO>();

        BookingResponseDTO booking = bookingService.getBooking(id);

        if (booking.getId() == null) {
            baseResponseDTO.setStatus(HttpStatus.NOT_FOUND.value());
            baseResponseDTO.setMessage(booking.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.NOT_FOUND);
        }

        baseResponseDTO.setStatus(HttpStatus.OK.value());
        baseResponseDTO.setData(booking);
        baseResponseDTO.setMessage(booking.getMessage());

        if (booking.getStatus() == 3) {
            baseResponseDTO.setMessage("WARNING: Booking is cancelled");
        }
        baseResponseDTO.setTimestamp(new Date());
        return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
    }

    /**
     * Update a booking.
     * 
     * @param id - ID of the booking to be updated
     * @param updateBookingDTO - Updated booking data
     * @param bindingResult - Validation result of the request
     * @return ResponseEntity containing BaseResponseDTO with Booking response DTO
     */
    @PutMapping("{id}/update")
    public ResponseEntity<BaseResponseDTO<BookingResponseDTO>> updateBooking(@PathVariable String id, @Valid @RequestBody UpdateBookingDTO updateBookingDTO, BindingResult bindingResult) {
        var baseResponseDTO = new BaseResponseDTO<BookingResponseDTO>();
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

        BookingResponseDTO booking = bookingService.updateBooking(updateBookingDTO);

        if (booking.getId() == null) {
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(booking.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }
        
        baseResponseDTO.setStatus(HttpStatus.CREATED.value());
        baseResponseDTO.setData(booking);
        baseResponseDTO.setMessage(booking.getMessage());
        baseResponseDTO.setTimestamp(new Date());
        return new ResponseEntity<>(baseResponseDTO, HttpStatus.CREATED);
    }
    
        /**
         * Cancel a booking.
         * 
         * @param id - ID of the booking to be cancelled
         * @return ResponseEntity containing BaseResponseDTO with Booking response DTO
         */
    @DeleteMapping("/{id}/delete")
    public ResponseEntity<BaseResponseDTO<BookingResponseDTO>> cancelBooking(
        @PathVariable String id) {
        
        var baseResponseDTO = new BaseResponseDTO<BookingResponseDTO>();

        try {
            int status = 0;

            BookingResponseDTO booking = bookingService.deleteBooking(id);
            if (booking.getId() == null) {
                status = HttpStatus.BAD_REQUEST.value();
                baseResponseDTO.setStatus(status);
                baseResponseDTO.setMessage(booking.getMessage());
                baseResponseDTO.setTimestamp(new Date());
                return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
            } else if (booking.getId() == null && booking.getMessage().contains("Successfully cancel booking with")) {
                status = HttpStatus.OK.value();
                baseResponseDTO.setStatus(status);
                baseResponseDTO.setData(booking);
                baseResponseDTO.setMessage(booking.getMessage());
                baseResponseDTO.setTimestamp(new Date());
                return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
            } else {
                status = HttpStatus.NOT_FOUND.value();
                baseResponseDTO.setStatus(status);
                baseResponseDTO.setMessage(booking.getMessage());
                baseResponseDTO.setTimestamp(new Date());
                return new ResponseEntity<>(baseResponseDTO, HttpStatus.NOT_FOUND);
            }

            
        } catch (Exception ex) {
            baseResponseDTO.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            baseResponseDTO.setMessage("Error in server: " + ex.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

        /**
         * Retrieve chart statistics for a given month and year.
         * 
         * @param month - Month of the year (1-12)
         * @param year - Year of the statistics (2000-2100)
         * @return ResponseEntity containing BaseResponseDTO with Booking chart response DTO
         */
    @GetMapping("/statistics")
    public ResponseEntity<BaseResponseDTO<BookingChartResponseDTO>> getBookingChart(
        @RequestParam int month,
        @RequestParam int year
    ) {
        var baseResponseDTO = new BaseResponseDTO<BookingChartResponseDTO>();

        if (month < 1 || month > 12 || year < 2000 || year > 2100) {
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage("Invalid month or year parameter");
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }

        BookingChartResponseDTO chartData = bookingService.getBookingChartData(month, year);

        baseResponseDTO.setStatus(HttpStatus.OK.value());
        baseResponseDTO.setData(chartData);
        baseResponseDTO.setMessage("Chart statistics retrieved successfully");
        baseResponseDTO.setTimestamp(new Date());
        return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
    }    

    /**
     * Handle payment callback for a booking.
     * 
     * @param id - ID of the booking to process payment callback for
     * @return ResponseEntity containing BaseResponseDTO with booking response DTO
     */
    @PostMapping("/{id}/payment-callback")
    public ResponseEntity<BaseResponseDTO<BookingResponseDTO>> paymentCallback(
        @PathVariable String id
    ) {
        var baseResponseDTO = new BaseResponseDTO<BookingResponseDTO>();
        BookingResponseDTO booking = bookingService.paymentCallback(id);
        if (booking.getId() == null) {
            baseResponseDTO.setStatus(HttpStatus.NOT_FOUND.value());
            baseResponseDTO.setMessage(booking.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.NOT_FOUND);
        }
        baseResponseDTO.setStatus(HttpStatus.OK.value());
        baseResponseDTO.setData(booking);
        baseResponseDTO.setMessage(booking.getMessage());
        baseResponseDTO.setTimestamp(new Date());
        return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
    }
}
