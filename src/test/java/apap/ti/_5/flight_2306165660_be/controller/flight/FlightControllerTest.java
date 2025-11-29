package apap.ti._5.flight_2306165660_be.controller.flight;

import apap.ti._5.flight_2306165660_be.dto.flight.request.flight.AddFlightDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.request.flight.UpdateFlightDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.response.BaseResponseDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.response.FlightResponseDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.response.FlightScheduleReminderDTO;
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

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class FlightControllerTest {

    @Mock
    private FlightService flightService;

    @Mock
    private BindingResult bindingResult;

    @InjectMocks
    private FlightController flightController;

    private FlightResponseDTO validFlightResponse;
    private FlightResponseDTO invalidFlightResponse;
    private FlightResponseDTO inactiveFlightResponse;

    @BeforeEach
    void setUp() {
        validFlightResponse = FlightResponseDTO.builder()
                .flightNumber("GA-101")
                .status("Scheduled")
                .inactive(false)
                .message("Success")
                .build();

        invalidFlightResponse = FlightResponseDTO.builder()
                .flightNumber(null)
                .message("Flight not found")
                .build();

        inactiveFlightResponse = FlightResponseDTO.builder()
                .flightNumber("GA-999")
                .status("Cancelled")
                .inactive(true)
                .message("Flight is inactive")
                .build();
    }

    // ========================== GET ALL FLIGHTS TESTS ==========================

    @Test
    void testGetAllFlights_Success() {
        List<FlightResponseDTO> flights = Arrays.asList(validFlightResponse);
        when(flightService.getAllFlights(any(), any(), any(), any(), any(), any())).thenReturn(flights);

        ResponseEntity<BaseResponseDTO<List<FlightResponseDTO>>> response =
                flightController.getAllFlights(null, null, null, null, null, null);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().getData().size());
        assertEquals("Flights data retrieved successfully", response.getBody().getMessage());
        verify(flightService, times(1)).getAllFlights(null, null, null, null, null, null);
    }

    @Test
    void testGetAllFlights_WithParams_Success() {
        List<FlightResponseDTO> flights = Arrays.asList(validFlightResponse);
        when(flightService.getAllFlights("CGK", "DPS", "Garuda", "1", "false", "GA"))
                .thenReturn(flights);

        ResponseEntity<BaseResponseDTO<List<FlightResponseDTO>>> response =
                flightController.getAllFlights("CGK", "DPS", "Garuda", "1", "false", "GA");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(flights, response.getBody().getData());
    }

    // ========================== GET FLIGHT BY ID TESTS ==========================

    @Test
    void testGetFlightsById_Success() {
        when(flightService.getFlight("GA-101")).thenReturn(validFlightResponse);

        ResponseEntity<BaseResponseDTO<FlightResponseDTO>> response =
                flightController.getFlightsById("GA-101");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(validFlightResponse, response.getBody().getData());
    }

    @Test
    void testGetFlightsById_NotFound() {
        when(flightService.getFlight("GA-XXX")).thenReturn(invalidFlightResponse);

        ResponseEntity<BaseResponseDTO<FlightResponseDTO>> response =
                flightController.getFlightsById("GA-XXX");

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("Flight not found", response.getBody().getMessage());
    }

    @Test
    void testGetFlightsById_Inactive_ShouldReturnBadRequest() {
        when(flightService.getFlight("GA-999")).thenReturn(inactiveFlightResponse);

        ResponseEntity<BaseResponseDTO<FlightResponseDTO>> response =
                flightController.getFlightsById("GA-999");

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Flight selected is inactive, detailed info can not be displayed.", response.getBody().getMessage());
    }

    // ========================== CREATE FLIGHT TESTS ==========================

    @Test
    void testCreateFlight_ValidationErrors_ShouldReturnBadRequest() {
        when(bindingResult.hasFieldErrors()).thenReturn(true);
        when(bindingResult.getFieldErrors()).thenReturn(List.of(new FieldError("addFlightDTO", "airlineId", "Airline ID Required")));

        ResponseEntity<BaseResponseDTO<FlightResponseDTO>> response =
                flightController.createFlight(new AddFlightDTO(), bindingResult);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertTrue(response.getBody().getMessage().contains("Airline ID Required"));
        verify(flightService, never()).createFlight(any());
    }

    @Test
    void testCreateFlight_ServiceFailure_ShouldReturnBadRequest() {
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(flightService.createFlight(any())).thenReturn(invalidFlightResponse);

        ResponseEntity<BaseResponseDTO<FlightResponseDTO>> response =
                flightController.createFlight(new AddFlightDTO(), bindingResult);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals(invalidFlightResponse.getMessage(), response.getBody().getMessage());
    }

    @Test
    void testCreateFlight_Success_ShouldReturnCreated() {
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(flightService.createFlight(any())).thenReturn(validFlightResponse);

        ResponseEntity<BaseResponseDTO<FlightResponseDTO>> response =
                flightController.createFlight(new AddFlightDTO(), bindingResult);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(validFlightResponse, response.getBody().getData());
        assertEquals("Flight created successfully", response.getBody().getMessage());
    }

    // ========================== UPDATE FLIGHT TESTS ==========================

    @Test
    void testUpdateFlight_ValidationErrors_ShouldReturnBadRequest() {
        when(bindingResult.hasFieldErrors()).thenReturn(true);
        when(bindingResult.getFieldErrors()).thenReturn(List.of(new FieldError("updateFlightDTO", "id", "ID Required")));

        ResponseEntity<BaseResponseDTO<FlightResponseDTO>> response =
                flightController.updateFlight("GA-101", new UpdateFlightDTO(), bindingResult);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertTrue(response.getBody().getMessage().contains("ID Required"));
        verify(flightService, never()).updateFlight(any());
    }

    @Test
    void testUpdateFlight_ServiceFailure_ShouldReturnBadRequest() {
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(flightService.updateFlight(any())).thenReturn(invalidFlightResponse);

        ResponseEntity<BaseResponseDTO<FlightResponseDTO>> response =
                flightController.updateFlight("GA-101", new UpdateFlightDTO(), bindingResult);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals(invalidFlightResponse.getMessage(), response.getBody().getMessage());
    }

    @Test
    void testUpdateFlight_Success_ShouldReturnCreated() {
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(flightService.updateFlight(any())).thenReturn(validFlightResponse);

        ResponseEntity<BaseResponseDTO<FlightResponseDTO>> response =
                flightController.updateFlight("GA-101", new UpdateFlightDTO(), bindingResult);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(validFlightResponse, response.getBody().getData());
        assertEquals("Flight updated successfully", response.getBody().getMessage());
    }

    // ========================== DELETE FLIGHT TESTS ==========================

    @Test
    void testDeleteFlight_ServiceFailure_ShouldReturnBadRequest() {
        when(flightService.deleteFlight("GA-XXX")).thenReturn(invalidFlightResponse);

        ResponseEntity<BaseResponseDTO<FlightResponseDTO>> response =
                flightController.deleteFlight("GA-XXX");

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals(invalidFlightResponse.getMessage(), response.getBody().getMessage());
    }

    @Test
    void testDeleteFlight_Success_ShouldReturnOk() {
        when(flightService.deleteFlight("GA-101")).thenReturn(validFlightResponse);

        ResponseEntity<BaseResponseDTO<FlightResponseDTO>> response =
                flightController.deleteFlight("GA-101");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(validFlightResponse, response.getBody().getData());
        assertEquals("Flight cancelled successfully", response.getBody().getMessage());
    }

    @Test
    void testDeleteFlight_Exception_ShouldReturnInternalServerError() {
        when(flightService.deleteFlight("GA-ERR")).thenThrow(new RuntimeException("DB Error"));

        ResponseEntity<BaseResponseDTO<FlightResponseDTO>> response =
                flightController.deleteFlight("GA-ERR");

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertTrue(response.getBody().getMessage().contains("DB Error"));
    }

    // ========================== GET FLIGHT REMINDER TESTS ==========================

    @Test
    void testGetFlightReminder_Empty_ShouldReturnOkWithNoUpcomingMessage() {
        when(flightService.getFlightReminder(anyInt(), any())).thenReturn(Collections.emptyList());

        ResponseEntity<BaseResponseDTO<List<FlightScheduleReminderDTO>>> response =
                flightController.getFlightReminder(3, null);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("No upcoming flights found.", response.getBody().getMessage());
        assertNull(response.getBody().getData()); // Based on logic: setData is not called if empty
    }

    @Test
    void testGetFlightReminder_Success_ShouldReturnList() {
        FlightScheduleReminderDTO reminder = FlightScheduleReminderDTO.builder()
                .flightNumber("GA-101")
                .build();
        List<FlightScheduleReminderDTO> list = List.of(reminder);

        when(flightService.getFlightReminder(anyInt(), any(UUID.class))).thenReturn(list);

        UUID userId = UUID.randomUUID();
        ResponseEntity<BaseResponseDTO<List<FlightScheduleReminderDTO>>> response =
                flightController.getFlightReminder(3, userId);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Upcoming flights retrieved successfully.", response.getBody().getMessage());
        assertEquals(1, response.getBody().getData().size());
        assertEquals("GA-101", response.getBody().getData().get(0).getFlightNumber());
    }
}