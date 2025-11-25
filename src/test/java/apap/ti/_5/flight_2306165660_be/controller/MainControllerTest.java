package apap.ti._5.flight_2306165660_be.controller;

import apap.ti._5.flight_2306165660_be.controller.flight.MainController;
import apap.ti._5.flight_2306165660_be.dto.flight.helper.HomeDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.response.AirlineResponseDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.response.BaseResponseDTO;
import apap.ti._5.flight_2306165660_be.service.flight.AirlineService;
import apap.ti._5.flight_2306165660_be.service.flight.BookingService;
import apap.ti._5.flight_2306165660_be.service.flight.FlightService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MainControllerTest {

    @Mock
    private FlightService flightService;

    @Mock
    private BookingService bookingService;

    @Mock
    private AirlineService airlineService;

    @InjectMocks
    private MainController mainController;

    @Test
    void testHelloWorld_Success_ShouldReturnDashboardData() {
        // Test: Memastikan endpoint /api mengembalikan data dashboard (HomeDTO) dengan benar.
        List<AirlineResponseDTO> dummyAirlines = List.of(
            new AirlineResponseDTO(),
            new AirlineResponseDTO(),
            new AirlineResponseDTO()
        );
        int expectedAirlineCount = dummyAirlines.size(); // 3
        
        int expectedFlightCount = 5;
        int expectedBookingCount = 10;

        when(airlineService.getAllAirlines()).thenReturn(dummyAirlines);
        when(flightService.getActiveFlightTodayQty()).thenReturn(expectedFlightCount);
        when(bookingService.getBookingCreatedTodayQty()).thenReturn(expectedBookingCount);

        ResponseEntity<BaseResponseDTO<HomeDTO>> response = mainController.helloWorld();
        
        // Cek response entity dan status
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());

        // Cek response body
        BaseResponseDTO<HomeDTO> responseBody = response.getBody();
        assertNotNull(responseBody);
        assertEquals(HttpStatus.OK.value(), responseBody.getStatus());
        assertEquals("Dashboard data retrieved successfully", responseBody.getMessage());

        // Cek data di dalam HomeDTO (data yang diagregasi)
        HomeDTO homeDTO = responseBody.getData();
        assertNotNull(homeDTO);
        assertEquals(expectedAirlineCount, homeDTO.getAirlineRegistered());
        assertEquals(expectedFlightCount, homeDTO.getActiveFlightToday());
        assertEquals(expectedBookingCount, homeDTO.getBookingMadeToday());

        // Pastikan setiap service dipanggil tepat satu kali
        verify(airlineService, times(1)).getAllAirlines();
        verify(flightService, times(1)).getActiveFlightTodayQty();
        verify(bookingService, times(1)).getBookingCreatedTodayQty();
    }
}