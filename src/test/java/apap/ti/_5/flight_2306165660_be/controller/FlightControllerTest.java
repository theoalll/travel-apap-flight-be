package apap.ti._5.flight_2306165660_be.controller;

import apap.ti._5.flight_2306165660_be.controller.flight.FlightController;
import apap.ti._5.flight_2306165660_be.dto.flight.helper.AirportDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.request.flight.AddFlightDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.request.flight.UpdateFlightDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.response.BaseResponseDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.response.FlightResponseDTO;
import apap.ti._5.flight_2306165660_be.service.flight.FlightService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FlightControllerTest {

    @Mock
    private FlightService flightService;

    @Mock
    private BindingResult bindingResult;

    @InjectMocks
    private FlightController flightController;

    private AddFlightDTO addFlightDTO;
    private UpdateFlightDTO updateFlightDTO;
    private FlightResponseDTO flightResponseDTO;
    private AirportDTO originAirport;
    private AirportDTO destinationAirport;

    @BeforeEach
    void setUp() {
        LocalDateTime departure = LocalDateTime.now().plusHours(2);
        LocalDateTime arrival = LocalDateTime.now().plusHours(4);

        originAirport = new AirportDTO("CGK", "Soekarno-Hatta", "Jakarta", "Indonesia");
        destinationAirport = new AirportDTO("DPS", "Ngurah Rai", "Denpasar", "Indonesia");

        // DTO untuk request
        addFlightDTO = AddFlightDTO.builder()
                .airlineId("GA")
                .airplaneId("GA-XYZ")
                .originAirportCode("CGK")
                .destinationAirportCode("DPS")
                .departureTime(departure)
                .arrivalTime(arrival)
                .status(1)
                // ... (properti lain)
                .build();

        updateFlightDTO = UpdateFlightDTO.builder()
                .id("GA-XYZ-001")
                .departureTime(departure.plusHours(1))
                .arrivalTime(arrival.plusHours(1))
                // ... (properti lain)
                .build();

        // DTO untuk response service
        flightResponseDTO = FlightResponseDTO.builder()
                .flightNumber("GA-XYZ-001")
                .airlineId("GA")
                .airplaneId("GA-XYZ")
                .originAirport(originAirport)
                .destinationAirport(destinationAirport)
                .departureTime(departure)
                .arrivalTime(arrival)
                .status("Scheduled")
                .message("Operation successful")
                .build();
    }

    // --- getAllFlights ---

    @Test
    void testGetAllFlights_Success() {
        // Menguji get all flights sukses dengan parameter
        String origin = "CGK";
        String dest = "DPS";
        String airline = "GA";
        String status = "1";
        String isInactive = "false";
        String keyword = "GA-XYZ";

        when(flightService.getAllFlights(origin, dest, airline, status, isInactive, keyword))
                .thenReturn(List.of(flightResponseDTO));

        ResponseEntity<BaseResponseDTO<List<FlightResponseDTO>>> response = 
                flightController.getAllFlights(origin, dest, airline, status, isInactive, keyword);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().getData().size());
        assertEquals("Flights data retrieved successfully", response.getBody().getMessage());
        verify(flightService, times(1)).getAllFlights(origin, dest, airline, status, isInactive, keyword);
    }

    // --- getFlightsById ---

    @Test
    void testGetFlightsById_Success() {
        // Menguji get flight by ID sukses
        when(flightService.getFlight("GA-XYZ-001")).thenReturn(flightResponseDTO);

        ResponseEntity<BaseResponseDTO<FlightResponseDTO>> response = flightController.getFlightsById("GA-XYZ-001");

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("GA-XYZ-001", response.getBody().getData().getFlightNumber());
        assertEquals(flightResponseDTO.getMessage(), response.getBody().getMessage());
        verify(flightService, times(1)).getFlight("GA-XYZ-001");
    }

    @Test
    void testGetFlightsById_Fail_NotFound() {
        // Menguji get flight by ID gagal (not found)
        FlightResponseDTO failResponse = FlightResponseDTO.builder().flightNumber(null).message("Flight not found").build();
        when(flightService.getFlight("XX-999")).thenReturn(failResponse);

        ResponseEntity<BaseResponseDTO<FlightResponseDTO>> response = flightController.getFlightsById("XX-999");

        assertNotNull(response);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertNull(response.getBody().getData());
        assertEquals("Flight not found", response.getBody().getMessage());
        verify(flightService, times(1)).getFlight("XX-999");
    }

    // --- createFlight ---

    @Test
    void testCreateFlight_Success() {
        // Menguji skenario sukses create flight
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(flightService.createFlight(any(AddFlightDTO.class))).thenReturn(flightResponseDTO);

        ResponseEntity<BaseResponseDTO<FlightResponseDTO>> response = flightController.createFlight(addFlightDTO, bindingResult);

        assertNotNull(response);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("GA-XYZ-001", response.getBody().getData().getFlightNumber());
        assertEquals("Flight created successfully", response.getBody().getMessage());
        verify(flightService, times(1)).createFlight(addFlightDTO);
    }

    @Test
    void testCreateFlight_Fail_ValidationErrors() {
        // Menguji create gagal karena validasi DTO
        when(bindingResult.hasFieldErrors()).thenReturn(true);
        when(bindingResult.getFieldErrors()).thenReturn(List.of(new FieldError("addFlightDTO", "airlineId", "Airline id is required")));

        ResponseEntity<BaseResponseDTO<FlightResponseDTO>> response = flightController.createFlight(addFlightDTO, bindingResult);

        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().getMessage().contains("Airline id is required"));
        verify(flightService, never()).createFlight(any());
    }

    @Test
    void testCreateFlight_Fail_ServiceReturnsNullId() {
        // Menguji create gagal karena service (misal: airline not found)
        FlightResponseDTO failResponse = FlightResponseDTO.builder().flightNumber(null).message("Airline not found").build();
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(flightService.createFlight(any(AddFlightDTO.class))).thenReturn(failResponse);

        ResponseEntity<BaseResponseDTO<FlightResponseDTO>> response = flightController.createFlight(addFlightDTO, bindingResult);

        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertNull(response.getBody().getData());
        assertEquals("Airline not found", response.getBody().getMessage());
        verify(flightService, times(1)).createFlight(addFlightDTO);
    }

    // --- updateFlight ---

    @Test
    void testUpdateFlight_Success() {
        // Menguji skenario sukses update flight
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(flightService.updateFlight(any(UpdateFlightDTO.class))).thenReturn(flightResponseDTO);

        ResponseEntity<BaseResponseDTO<FlightResponseDTO>> response = flightController.updateFlight("GA-XYZ-001", updateFlightDTO, bindingResult);

        assertNotNull(response);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("GA-XYZ-001", response.getBody().getData().getFlightNumber());
        assertEquals("Flight updated successfully", response.getBody().getMessage());
        verify(flightService, times(1)).updateFlight(updateFlightDTO);
    }

    @Test
    void testUpdateFlight_Fail_ValidationErrors() {
        // Menguji update gagal karena validasi DTO
        when(bindingResult.hasFieldErrors()).thenReturn(true);
        when(bindingResult.getFieldErrors()).thenReturn(List.of(new FieldError("updateFlightDTO", "departureTime", "Departure time is required")));

        ResponseEntity<BaseResponseDTO<FlightResponseDTO>> response = flightController.updateFlight("GA-XYZ-001", updateFlightDTO, bindingResult);

        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().getMessage().contains("Departure time is required"));
        verify(flightService, never()).updateFlight(any());
    }

    @Test
    void testUpdateFlight_Fail_ServiceReturnsNullId() {
        // Menguji update gagal karena service (misal: flight not found)
        FlightResponseDTO failResponse = FlightResponseDTO.builder().flightNumber(null).message("Flight not found").build();
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(flightService.updateFlight(any(UpdateFlightDTO.class))).thenReturn(failResponse);

        ResponseEntity<BaseResponseDTO<FlightResponseDTO>> response = flightController.updateFlight("GA-XYZ-001", updateFlightDTO, bindingResult);

        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertNull(response.getBody().getData());
        assertEquals("Flight not found", response.getBody().getMessage());
        verify(flightService, times(1)).updateFlight(updateFlightDTO);
    }

    // --- deleteFlight ---

    @Test
    void testDeleteFlight_Success() {
        // Menguji skenario sukses delete flight (cancel)
        when(flightService.deleteFlight("GA-XYZ-001")).thenReturn(flightResponseDTO);

        ResponseEntity<BaseResponseDTO<FlightResponseDTO>> response = flightController.deleteFlight("GA-XYZ-001");

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("GA-XYZ-001", response.getBody().getData().getFlightNumber());
        assertEquals("Flight cancelled successfully", response.getBody().getMessage());
        verify(flightService, times(1)).deleteFlight("GA-XYZ-001");
    }

    @Test
    void testDeleteFlight_Fail_BadRequest() {
        // Menguji delete gagal karena bad request (misal: flight not found atau in use)
        FlightResponseDTO failResponse = FlightResponseDTO.builder().flightNumber(null).message("Flight has active bookings").build();
        when(flightService.deleteFlight("GA-XYZ-001")).thenReturn(failResponse);

        ResponseEntity<BaseResponseDTO<FlightResponseDTO>> response = flightController.deleteFlight("GA-XYZ-001");

        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertNull(response.getBody().getData());
        assertEquals("Flight has active bookings", response.getBody().getMessage());
        verify(flightService, times(1)).deleteFlight("GA-XYZ-001");
    }

    @Test
    void testDeleteFlight_Fail_InternalServerError() {
        // Menguji delete gagal karena exception
        String exceptionMessage = "Database connection error";
        when(flightService.deleteFlight("GA-XYZ-001")).thenThrow(new RuntimeException(exceptionMessage));

        ResponseEntity<BaseResponseDTO<FlightResponseDTO>> response = flightController.deleteFlight("GA-XYZ-001");

        assertNotNull(response);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertNull(response.getBody().getData());
        assertEquals("Error in server: " + exceptionMessage, response.getBody().getMessage());
        verify(flightService, times(1)).deleteFlight("GA-XYZ-001");
    }

    // --- /airports & /airports/{id} ---

    @Test
    void testGetAllAirports_ReturnsOk() {
        // Menguji endpoint /airports mengembalikan OK
        ResponseEntity<BaseResponseDTO<List<AirportDTO>>> response = flightController.getAllAirports();
        
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    void testGetAirport_ReturnsOk_IfAirportExists() {
        // Menguji endpoint /airports/{id} mengembalikan OK
        try {
            ResponseEntity<BaseResponseDTO<AirportDTO>> response = flightController.getAirport("LHR");
            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertNotNull(response.getBody().getData());
            assertEquals("LHR", response.getBody().getData().getCode());
        } catch (Exception e) {
            fail("Test failed due to external dependency issue or data change: " + e.getMessage());
        }
    }
}