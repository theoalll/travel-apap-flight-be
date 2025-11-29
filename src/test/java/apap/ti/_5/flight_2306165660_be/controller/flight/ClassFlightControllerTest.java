package apap.ti._5.flight_2306165660_be.controller.flight;

import apap.ti._5.flight_2306165660_be.dto.flight.request.classFlight.AddClassFlightDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.request.classFlight.UpdateClassFlightDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.response.BaseResponseDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.response.ClassFlightResponseDTO;
import apap.ti._5.flight_2306165660_be.service.flight.ClassFlightService;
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

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ClassFlightControllerTest {

    @Mock
    private ClassFlightService classFlightService;

    @Mock
    private BindingResult bindingResult;

    @InjectMocks
    private ClassFlightController classFlightController;

    private ClassFlightResponseDTO validClassFlightResponse;
    private AddClassFlightDTO addClassFlightDTO;
    private UpdateClassFlightDTO updateClassFlightDTO;

    @BeforeEach
    void setUp() {
        validClassFlightResponse = ClassFlightResponseDTO.builder()
                .id(1)
                .classType("Economy")
                .seatCapacity(100)
                .availableSeats(100)
                .price(1000000)
                .message("Success")
                .build();

        addClassFlightDTO = AddClassFlightDTO.builder()
                .flightId("F001")
                .classType("Economy")
                .seatCapacity(100)
                .price(1000000)
                .build();

        updateClassFlightDTO = UpdateClassFlightDTO.builder()
                .id(1)
                .flightId("F001")
                .classType("Economy")
                .seatCapacity(100)
                .price(1200000)
                .build();
    }

    // ================= GET ALL CLASS FLIGHTS =================

    @Test
    void testGetAllClassFlights_Success() {
        when(classFlightService.getAllClassFlights()).thenReturn(Collections.singletonList(validClassFlightResponse));

        ResponseEntity<BaseResponseDTO<List<ClassFlightResponseDTO>>> response = classFlightController.getAllClassFlights();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().getData().size());
        assertEquals("Class flights data retrieved successfully", response.getBody().getMessage());
        verify(classFlightService, times(1)).getAllClassFlights();
    }

    // ================= CREATE CLASS FLIGHT =================

    @Test
    void testCreateClassFlight_Success() {
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(classFlightService.createClassFlight(any(AddClassFlightDTO.class))).thenReturn(validClassFlightResponse);

        ResponseEntity<BaseResponseDTO<ClassFlightResponseDTO>> response = 
            classFlightController.createClassFlight(addClassFlightDTO, bindingResult);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(validClassFlightResponse, response.getBody().getData());
        assertEquals("Success", response.getBody().getMessage());
    }

    @Test
    void testCreateClassFlight_ValidationError() {
        when(bindingResult.hasFieldErrors()).thenReturn(true);
        FieldError fieldError = new FieldError("addClassFlightDTO", "classType", "Class Type is required");
        when(bindingResult.getFieldErrors()).thenReturn(List.of(fieldError));

        ResponseEntity<BaseResponseDTO<ClassFlightResponseDTO>> response = 
            classFlightController.createClassFlight(addClassFlightDTO, bindingResult);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().getMessage().contains("Class Type is required"));
        verify(classFlightService, never()).createClassFlight(any());
    }

    @Test
    void testCreateClassFlight_ServiceFailure_IdNull() {
        ClassFlightResponseDTO failedResponse = ClassFlightResponseDTO.builder()
                .id(null)
                .message("Failed to create class flight")
                .build();

        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(classFlightService.createClassFlight(any(AddClassFlightDTO.class))).thenReturn(failedResponse);

        ResponseEntity<BaseResponseDTO<ClassFlightResponseDTO>> response = 
            classFlightController.createClassFlight(addClassFlightDTO, bindingResult);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Failed to create class flight", response.getBody().getMessage());
    }

    // ================= UPDATE CLASS FLIGHT =================

    @Test
    void testUpdateClassFlight_Success() {
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(classFlightService.updateClassFlight(any(UpdateClassFlightDTO.class))).thenReturn(validClassFlightResponse);

        ResponseEntity<BaseResponseDTO<ClassFlightResponseDTO>> response = 
            classFlightController.updateClassFlight(updateClassFlightDTO, bindingResult);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(validClassFlightResponse, response.getBody().getData());
        assertEquals("Success", response.getBody().getMessage());
    }

    @Test
    void testUpdateClassFlight_ValidationError() {
        when(bindingResult.hasFieldErrors()).thenReturn(true);
        FieldError fieldError = new FieldError("updateClassFlightDTO", "id", "ID is required");
        when(bindingResult.getFieldErrors()).thenReturn(List.of(fieldError));

        ResponseEntity<BaseResponseDTO<ClassFlightResponseDTO>> response = 
            classFlightController.updateClassFlight(updateClassFlightDTO, bindingResult);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().getMessage().contains("ID is required"));
        verify(classFlightService, never()).updateClassFlight(any());
    }

    @Test
    void testUpdateClassFlight_ServiceFailure_IdNull() {
        ClassFlightResponseDTO failedResponse = ClassFlightResponseDTO.builder()
                .id(null)
                .message("Failed to update class flight")
                .build();

        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(classFlightService.updateClassFlight(any(UpdateClassFlightDTO.class))).thenReturn(failedResponse);

        ResponseEntity<BaseResponseDTO<ClassFlightResponseDTO>> response = 
            classFlightController.updateClassFlight(updateClassFlightDTO, bindingResult);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Failed to update class flight", response.getBody().getMessage());
    }

    // ================= DELETE CLASS FLIGHT =================

    @Test
    void testDeleteClassFlight_Success() {
        when(classFlightService.deleteClassFlight(1)).thenReturn(validClassFlightResponse);

        ResponseEntity<BaseResponseDTO<ClassFlightResponseDTO>> response = classFlightController.deleteClassFlight(1);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(validClassFlightResponse, response.getBody().getData());
        assertEquals("Success", response.getBody().getMessage());
    }

    @Test
    void testDeleteClassFlight_NotFound() {
        ClassFlightResponseDTO notFoundResponse = ClassFlightResponseDTO.builder()
                .id(null)
                .message("Class flight not found")
                .build();

        when(classFlightService.deleteClassFlight(99)).thenReturn(notFoundResponse);

        ResponseEntity<BaseResponseDTO<ClassFlightResponseDTO>> response = classFlightController.deleteClassFlight(99);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Class flight not found", response.getBody().getMessage());
    }

    @Test
    void testDeleteClassFlight_InternalServerError() {
        when(classFlightService.deleteClassFlight(eq(1))).thenThrow(new RuntimeException("Database error"));

        ResponseEntity<BaseResponseDTO<ClassFlightResponseDTO>> response = classFlightController.deleteClassFlight(1);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().getMessage().contains("Error in server"));
        assertTrue(response.getBody().getMessage().contains("Database error"));
    }
}