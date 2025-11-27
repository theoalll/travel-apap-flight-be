package apap.ti._5.flight_2306165660_be.controller.flight;

import java.util.Date;
import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import apap.ti._5.flight_2306165660_be.dto.flight.external.response.CustomerResponseDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.helper.HomeDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.response.AirlineResponseDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.response.BaseResponseDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.response.FlightResponseDTO;
import apap.ti._5.flight_2306165660_be.security.jwt.AuthPrincipal;
import apap.ti._5.flight_2306165660_be.security.jwt.JwtToAuthPrincipalConverter;
import apap.ti._5.flight_2306165660_be.service.flight.AirlineService;
import apap.ti._5.flight_2306165660_be.service.flight.BookingService;
import apap.ti._5.flight_2306165660_be.service.flight.FlightService;
import lombok.AllArgsConstructor;


@Controller
@AllArgsConstructor
public class MainController {

    private FlightService flightService;
    private BookingService bookingService;
    private AirlineService airlineService;
    private JwtToAuthPrincipalConverter jwtToAuthPrincipalConverter;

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
    
    @GetMapping("/api/user")
    public ResponseEntity<String> getUser() {
        String response = "";
        response += "User ID: " + jwtToAuthPrincipalConverter.getAuthenticatedPrincipal().getUserId() + "\n";
        response += "Username: " + jwtToAuthPrincipalConverter.getAuthenticatedPrincipal().getUsername() + "\n";
        response += "Email: " + jwtToAuthPrincipalConverter.getAuthenticatedPrincipal().getEmail() + "\n";
        response += "Role: " + jwtToAuthPrincipalConverter.getAuthenticatedPrincipal().getRole() + "\n";
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @GetMapping("api/profile/customers/{id}")
    public ResponseEntity<BaseResponseDTO<AuthPrincipal>> getCustomerById(@PathVariable UUID id) {
        var baseResponseDTO = new BaseResponseDTO<AuthPrincipal>();

        if (SecurityContextHolder.getContext().getAuthentication() != null &&
            SecurityContextHolder.getContext().getAuthentication().getPrincipal() instanceof AuthPrincipal) {
            
            AuthPrincipal loggedInUser = (AuthPrincipal) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            baseResponseDTO.setStatus(HttpStatus.OK.value());
            baseResponseDTO.setMessage("user retrieved successfully");
            baseResponseDTO.setData(loggedInUser);
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);

        }
        return null;
    }
}
