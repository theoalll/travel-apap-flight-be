package apap.ti._5.flight_2306165660_be.controller.flight;

import apap.ti._5.flight_2306165660_be.dto.flight.request.passenger.AddPassangerDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.request.passenger.UpdatePassengerDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.response.BaseResponseDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.response.PassengerResponseDTO;
import apap.ti._5.flight_2306165660_be.service.flight.PassengerService;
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
import java.util.Date;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class PassengerControllerTest {

    @Mock
    private PassengerService passengerService;

    @Mock
    private BindingResult bindingResult;

    @InjectMocks
    private PassengerController passengerController;

    private PassengerResponseDTO passengerResponseDTO;
    private AddPassangerDTO addPassangerDTO;
    private UpdatePassengerDTO updatePassengerDTO;
    private UUID passengerId;

    @BeforeEach
    void setUp() {
        passengerId = UUID.randomUUID();

        passengerResponseDTO = PassengerResponseDTO.builder()
                .id(passengerId)
                .fullName("John Doe")
                .gender(1)
                .idPassport("A1234567")
                .message("Success")
                .build();

        addPassangerDTO = AddPassangerDTO.builder()
                .fullName("John Doe")
                .birthDate(new Date())
                .gender(1)
                .idPassport("A1234567")
                .build();

        updatePassengerDTO = UpdatePassengerDTO.builder()
                .id(passengerId)
                .fullName("John Doe Updated")
                .birthDate(new Date())
                .gender(1)
                .idPassport("A1234567")
                .build();
    }

    // ================= GET ALL PASSENGERS =================

    @Test
    void testGetAllPassengers_Success() {
        when(passengerService.getAllPassengers()).thenReturn(Collections.singletonList(passengerResponseDTO));

        ResponseEntity<BaseResponseDTO<List<PassengerResponseDTO>>> response = passengerController.getAllPassengers();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().getData().size());
        assertEquals("Passengers data retrieved successfully", response.getBody().getMessage());
        verify(passengerService, times(1)).getAllPassengers();
    }

    // ================= CREATE PASSENGER =================

    @Test
    void testCreatePassenger_Success() {
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(passengerService.createPassenger(any(AddPassangerDTO.class))).thenReturn(passengerResponseDTO);

        ResponseEntity<BaseResponseDTO<PassengerResponseDTO>> response = 
            passengerController.createPassenger(addPassangerDTO, bindingResult);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(passengerResponseDTO, response.getBody().getData());
        assertEquals("Success", response.getBody().getMessage());
    }

    @Test
    void testCreatePassenger_ValidationError() {
        when(bindingResult.hasFieldErrors()).thenReturn(true);
        FieldError fieldError = new FieldError("addPassangerDTO", "fullName", "Full Name is required");
        when(bindingResult.getFieldErrors()).thenReturn(List.of(fieldError));

        ResponseEntity<BaseResponseDTO<PassengerResponseDTO>> response = 
            passengerController.createPassenger(addPassangerDTO, bindingResult);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().getMessage().contains("Full Name is required"));
        verify(passengerService, never()).createPassenger(any());
    }

    @Test
    void testCreatePassenger_ServiceFailure_IdNull() {
        PassengerResponseDTO failedResponse = PassengerResponseDTO.builder()
                .id(null)
                .message("Failed to create passenger")
                .build();

        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(passengerService.createPassenger(any(AddPassangerDTO.class))).thenReturn(failedResponse);

        ResponseEntity<BaseResponseDTO<PassengerResponseDTO>> response = 
            passengerController.createPassenger(addPassangerDTO, bindingResult);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Failed to create passenger", response.getBody().getMessage());
    }

    // ================= UPDATE PASSENGER =================

    @Test
    void testUpdatePassenger_Success() {
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(passengerService.updatePassenger(any(UpdatePassengerDTO.class))).thenReturn(passengerResponseDTO);

        ResponseEntity<BaseResponseDTO<PassengerResponseDTO>> response = 
            passengerController.updatePassenger(updatePassengerDTO, bindingResult);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(passengerResponseDTO, response.getBody().getData());
        assertEquals("Success", response.getBody().getMessage());
    }

    @Test
    void testUpdatePassenger_ValidationError() {
        when(bindingResult.hasFieldErrors()).thenReturn(true);
        FieldError fieldError = new FieldError("updatePassengerDTO", "id", "ID is required");
        when(bindingResult.getFieldErrors()).thenReturn(List.of(fieldError));

        ResponseEntity<BaseResponseDTO<PassengerResponseDTO>> response = 
            passengerController.updatePassenger(updatePassengerDTO, bindingResult);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().getMessage().contains("ID is required"));
        verify(passengerService, never()).updatePassenger(any());
    }

    @Test
    void testUpdatePassenger_ServiceFailure_IdNull() {
        PassengerResponseDTO failedResponse = PassengerResponseDTO.builder()
                .id(null)
                .message("Failed to update passenger")
                .build();

        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(passengerService.updatePassenger(any(UpdatePassengerDTO.class))).thenReturn(failedResponse);

        ResponseEntity<BaseResponseDTO<PassengerResponseDTO>> response = 
            passengerController.updatePassenger(updatePassengerDTO, bindingResult);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Failed to update passenger", response.getBody().getMessage());
    }

    // ================= DELETE PASSENGER =================

    @Test
    void testDeletePassenger_Success() {
        passengerResponseDTO.setMessage("Passenger deleted successfully");
        when(passengerService.deletePassenger(passengerId)).thenReturn(passengerResponseDTO);

        ResponseEntity<BaseResponseDTO<PassengerResponseDTO>> response = passengerController.deletePassenger(passengerId);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().getMessage().contains("deleted successfully"));
    }

    @Test
    void testDeletePassenger_NotFound_IdNull() {
        PassengerResponseDTO notFoundResponse = PassengerResponseDTO.builder()
                .id(null)
                .message("Passenger not found")
                .build();

        when(passengerService.deletePassenger(passengerId)).thenReturn(notFoundResponse);

        ResponseEntity<BaseResponseDTO<PassengerResponseDTO>> response = passengerController.deletePassenger(passengerId);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Passenger not found", response.getBody().getMessage());
    }

    @Test
    void testDeletePassenger_BadRequest_MessageNotSuccess() {
        // ID is NOT null, but message does NOT contain "deleted successfully"
        passengerResponseDTO.setMessage("Failed to delete because it is used");
        when(passengerService.deletePassenger(passengerId)).thenReturn(passengerResponseDTO);

        ResponseEntity<BaseResponseDTO<PassengerResponseDTO>> response = passengerController.deletePassenger(passengerId);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Failed to delete because it is used", response.getBody().getMessage());
    }

    @Test
    void testDeletePassenger_InternalServerError() {
        when(passengerService.deletePassenger(eq(passengerId))).thenThrow(new RuntimeException("Database error"));

        ResponseEntity<BaseResponseDTO<PassengerResponseDTO>> response = passengerController.deletePassenger(passengerId);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().getMessage().contains("Error in server"));
        assertTrue(response.getBody().getMessage().contains("Database error"));
    }
}