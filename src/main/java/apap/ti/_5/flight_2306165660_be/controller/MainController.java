package apap.ti._5.flight_2306165660_be.controller;

import java.util.Date;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import apap.ti._5.flight_2306165660_be.dto.helper.HomeDTO;
import apap.ti._5.flight_2306165660_be.dto.response.AirlineResponseDTO;
import apap.ti._5.flight_2306165660_be.dto.response.BaseResponseDTO;
import apap.ti._5.flight_2306165660_be.service.AirlineService;
import apap.ti._5.flight_2306165660_be.service.BookingService;
import apap.ti._5.flight_2306165660_be.service.FlightService;


@Controller
public class MainController {

    private FlightService flightService;
    private BookingService bookingService;
    private AirlineService airlineService;

    public MainController(
        FlightService flightService,
        BookingService bookingService,
        AirlineService airlineService
    ) {
        this.flightService = flightService;
        this.bookingService = bookingService;
        this.airlineService = airlineService;
    }

    @GetMapping({"/api"})
    public ResponseEntity<BaseResponseDTO<HomeDTO>> helloWorld() {
        var baseResponseDTO = new BaseResponseDTO<HomeDTO>();
        
        List<AirlineResponseDTO> airlines = airlineService.getAllAirlines();
        
        HomeDTO homeDTO = HomeDTO.builder()
            .activeFlightToday(flightService.getActiveFlightTodayQty())
            .airlineRegistered(airlines.size())
            .bookingMadeToday(bookingService.getBookingCreatedTodayQty())
            .build();

        baseResponseDTO.setStatus(HttpStatus.OK.value());
        baseResponseDTO.setData(homeDTO);
        baseResponseDTO.setMessage("Dashboard data retrieved successfully");
        baseResponseDTO.setTimestamp(new Date());
        return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
    }
    
}
