package apap.ti._5.flight_2306165660_be.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import apap.ti._5.flight_2306165660_be.dto.helper.BookingStatisticsDTO;
import apap.ti._5.flight_2306165660_be.dto.response.AirplaneResponseDTO;
import apap.ti._5.flight_2306165660_be.dto.response.BaseResponseDTO;
import apap.ti._5.flight_2306165660_be.service.BookingService;

import java.util.Date;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;


@RestController
@RequestMapping("/api/bookings")
public class BookingController {
    
    private BookingService bookingService;

    public BookingController(
            BookingService bookingService
        ) {
        this.bookingService = bookingService;
    }

    @GetMapping("/statistics")
    public ResponseEntity<BaseResponseDTO<BookingStatisticsDTO>> getBookingStatistics(@RequestParam int month) {
        var baseResponseDTO = new BaseResponseDTO<BookingStatisticsDTO>();

        if (month < 1 | month > 12) {
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage("Month is not valid");
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }

        BookingStatisticsDTO stat = bookingService.generateBookingStatistics(month);

        baseResponseDTO.setStatus(HttpStatus.OK.value());
        baseResponseDTO.setData(stat);
        baseResponseDTO.setMessage("Statistics data retrieved successfully");
        baseResponseDTO.setTimestamp(new Date());
        return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
    }
    
}
