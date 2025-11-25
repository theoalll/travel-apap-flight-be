package apap.ti._5.flight_2306165660_be.controller;

import apap.ti._5.flight_2306165660_be.controller.flight.ClassFlightController;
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

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClassFlightControllerTest {

    @Mock
    private ClassFlightService classFlightService;

    @Mock
    private BindingResult bindingResult;

    @InjectMocks
    private ClassFlightController classFlightController;

    private AddClassFlightDTO addClassFlightDTO;
    private UpdateClassFlightDTO updateClassFlightDTO;
    private ClassFlightResponseDTO classFlightResponseDTO;

    @BeforeEach
    void setUp() {
        // DTO untuk request
        addClassFlightDTO = AddClassFlightDTO.builder()
                .flightId("GA-XYZ-001")
                .classType("Economy")
                .seatCapacity(150)
                .price(1000000)
                .build();

        updateClassFlightDTO = UpdateClassFlightDTO.builder()
                .id(1)
                .flightId("GA-XYZ-001")
                .classType("Economy")
                .seatCapacity(160)
                .price(1100000)
                .build();

        // DTO untuk response service
        classFlightResponseDTO = ClassFlightResponseDTO.builder()
                .id(1)
                .classType("Economy")
                .seatCapacity(150)
                .availableSeats(150)
                .price(1000000)
                .message("Created successfully")
                .build();
    }

    // --- getAllClassFlights ---

    @Test
    void testGetAllClassFlights_Success() {
        // Menguji get all class flights sukses
        when(classFlightService.getAllClassFlights()).thenReturn(List.of(classFlightResponseDTO));

        ResponseEntity<BaseResponseDTO<List<ClassFlightResponseDTO>>> response = classFlightController.getAllClassFlights();

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().getData().size());
        assertEquals("Class flights data retrieved successfully", response.getBody().getMessage());
        verify(classFlightService, times(1)).getAllClassFlights();
    }

    // --- createClassFlight ---

    @Test
    void testCreateClassFlight_Success() {
        // Menguji skenario sukses create class flight
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(classFlightService.createClassFlight(any(AddClassFlightDTO.class))).thenReturn(classFlightResponseDTO);

        ResponseEntity<BaseResponseDTO<ClassFlightResponseDTO>> response = classFlightController.createClassFlight(addClassFlightDTO, bindingResult);

        assertNotNull(response);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().getData().getId());
        assertEquals("Created successfully", response.getBody().getMessage());
        verify(classFlightService, times(1)).createClassFlight(addClassFlightDTO);
    }

    @Test
    void testCreateClassFlight_Fail_ValidationErrors() {
        // Menguji create gagal karena validasi DTO
        when(bindingResult.hasFieldErrors()).thenReturn(true);
        when(bindingResult.getFieldErrors()).thenReturn(List.of(new FieldError("addClassFlightDTO", "flightId", "Flight id is required")));

        ResponseEntity<BaseResponseDTO<ClassFlightResponseDTO>> response = classFlightController.createClassFlight(addClassFlightDTO, bindingResult);

        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().getMessage().contains("Flight id is required"));
        verify(classFlightService, never()).createClassFlight(any());
    }

    @Test
    void testCreateClassFlight_Fail_ServiceReturnsNullId() {
        // Menguji create gagal karena service (misal: flight not found)
        ClassFlightResponseDTO failResponse = ClassFlightResponseDTO.builder().id(null).message("Flight not found").build();
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(classFlightService.createClassFlight(any(AddClassFlightDTO.class))).thenReturn(failResponse);

        ResponseEntity<BaseResponseDTO<ClassFlightResponseDTO>> response = classFlightController.createClassFlight(addClassFlightDTO, bindingResult);

        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertNull(response.getBody().getData());
        assertEquals("Flight not found", response.getBody().getMessage());
        verify(classFlightService, times(1)).createClassFlight(addClassFlightDTO);
    }

    // --- updateClassFlight ---

    @Test
    void testUpdateClassFlight_Success() {
        // Menguji skenario sukses update class flight
        classFlightResponseDTO.setMessage("Updated successfully");
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(classFlightService.updateClassFlight(any(UpdateClassFlightDTO.class))).thenReturn(classFlightResponseDTO);

        ResponseEntity<BaseResponseDTO<ClassFlightResponseDTO>> response = classFlightController.updateClassFlight(updateClassFlightDTO, bindingResult);

        assertNotNull(response);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().getData().getId());
        assertEquals("Updated successfully", response.getBody().getMessage());
        verify(classFlightService, times(1)).updateClassFlight(updateClassFlightDTO);
    }

    @Test
    void testUpdateClassFlight_Fail_ValidationErrors() {
        // Menguji update gagal karena validasi DTO
        when(bindingResult.hasFieldErrors()).thenReturn(true);
        when(bindingResult.getFieldErrors()).thenReturn(List.of(new FieldError("updateClassFlightDTO", "seatCapacity", "Seat capacity must be positive")));

        ResponseEntity<BaseResponseDTO<ClassFlightResponseDTO>> response = classFlightController.updateClassFlight(updateClassFlightDTO, bindingResult);

        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().getMessage().contains("Seat capacity must be positive"));
        verify(classFlightService, never()).updateClassFlight(any());
    }

    @Test
    void testUpdateClassFlight_Fail_ServiceReturnsNullId() {
        // Menguji update gagal karena service (misal: class flight not found)
        ClassFlightResponseDTO failResponse = ClassFlightResponseDTO.builder().id(null).message("Class flight not found").build();
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(classFlightService.updateClassFlight(any(UpdateClassFlightDTO.class))).thenReturn(failResponse);

        ResponseEntity<BaseResponseDTO<ClassFlightResponseDTO>> response = classFlightController.updateClassFlight(updateClassFlightDTO, bindingResult);

        assertNotNull(response);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertNull(response.getBody().getData());
        assertEquals("Class flight not found", response.getBody().getMessage());
        verify(classFlightService, times(1)).updateClassFlight(updateClassFlightDTO);
    }

    // --- deleteClassFlight ---

    @Test
    void testDeleteClassFlight_Success() {
        // Menguji skenario sukses delete class flight
        classFlightResponseDTO.setMessage("Deleted successfully");
        when(classFlightService.deleteClassFlight(1)).thenReturn(classFlightResponseDTO);

        ResponseEntity<BaseResponseDTO<ClassFlightResponseDTO>> response = classFlightController.deleteClassFlight(1);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().getData().getId());
        assertEquals("Deleted successfully", response.getBody().getMessage());
        verify(classFlightService, times(1)).deleteClassFlight(1);
    }

    @Test
    void testDeleteClassFlight_Fail_NotFound() {
        // Menguji delete gagal karena not found
        ClassFlightResponseDTO failResponse = ClassFlightResponseDTO.builder().id(null).message("Class flight not found").build();
        when(classFlightService.deleteClassFlight(999)).thenReturn(failResponse);

        ResponseEntity<BaseResponseDTO<ClassFlightResponseDTO>> response = classFlightController.deleteClassFlight(999);

        assertNotNull(response);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertNull(response.getBody().getData());
        assertEquals("Class flight not found", response.getBody().getMessage());
        verify(classFlightService, times(1)).deleteClassFlight(999);
    }

    @Test
    void testDeleteClassFlight_Fail_InternalServerError() {
        // Menguji delete gagal karena exception
        String exceptionMessage = "Database connection error";
        when(classFlightService.deleteClassFlight(1)).thenThrow(new RuntimeException(exceptionMessage));

        ResponseEntity<BaseResponseDTO<ClassFlightResponseDTO>> response = classFlightController.deleteClassFlight(1);

        assertNotNull(response);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertNull(response.getBody().getData());
        assertEquals("Error in server: " + exceptionMessage, response.getBody().getMessage());
        verify(classFlightService, times(1)).deleteClassFlight(1);
    }
}