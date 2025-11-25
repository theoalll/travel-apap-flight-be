package apap.ti._5.flight_2306165660_be.controller;

import apap.ti._5.flight_2306165660_be.controller.flight.PassengerController;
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

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PassengerControllerTest {

    @Mock
    private PassengerService passengerService;

    @Mock
    private BindingResult bindingResult;

    @InjectMocks
    private PassengerController passengerController;

    private AddPassangerDTO addPassangerDTO;
    private UpdatePassengerDTO updatePassengerDTO;
    private PassengerResponseDTO passengerResponseDTO;
    private UUID testUuid;

    @BeforeEach
    void setUp() {
        testUuid = UUID.randomUUID();

        // DTO untuk request
        addPassangerDTO = AddPassangerDTO.builder()
                .fullName("Budi Doremi")
                .birthDate(new Date())
                .gender(1)
                .idPassport("A1234567")
                .build();

        updatePassengerDTO = UpdatePassengerDTO.builder()
                .id(testUuid)
                .fullName("Budi S. Doremi")
                .birthDate(new Date())
                .gender(1)
                .idPassport("A1234567")
                .build();

        // DTO untuk response service
        passengerResponseDTO = PassengerResponseDTO.builder()
                .id(testUuid)
                .fullName("Budi Doremi")
                .birthDate(new Date())
                .gender(1)
                .idPassport("A1234567")
                .message("Operation successful")
                .createdAt(LocalDateTime.now())
                .build();
    }

    // --- getAllPassengers ---

    @Test
    void testGetAllPassengers_Success() {
        // Menguji get all passengers sukses
        when(passengerService.getAllPassengers()).thenReturn(List.of(passengerResponseDTO));

        ResponseEntity<BaseResponseDTO<List<PassengerResponseDTO>>> response = passengerController.getAllPassengers();

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().getData().size());
        assertEquals("Passengers data retrieved successfully", response.getBody().getMessage());
        verify(passengerService, times(1)).getAllPassengers();
    }

    // --- createPassenger ---

    @Test
    void testCreatePassenger_Success() {
        // Menguji skenario sukses create passenger
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(passengerService.createPassenger(any(AddPassangerDTO.class))).thenReturn(passengerResponseDTO);

        ResponseEntity<BaseResponseDTO<PassengerResponseDTO>> response = passengerController.createPassenger(addPassangerDTO, bindingResult);

        assertNotNull(response);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(testUuid, response.getBody().getData().getId());
        assertEquals(passengerResponseDTO.getMessage(), response.getBody().getMessage());
        verify(passengerService, times(1)).createPassenger(addPassangerDTO);
    }

    @Test
    void testCreatePassenger_Fail_ValidationErrors() {
        // Menguji create gagal karena validasi DTO
        when(bindingResult.hasFieldErrors()).thenReturn(true);
        when(bindingResult.getFieldErrors()).thenReturn(List.of(new FieldError("addPassangerDTO", "fullName", "Full name is required")));

        ResponseEntity<BaseResponseDTO<PassengerResponseDTO>> response = passengerController.createPassenger(addPassangerDTO, bindingResult);

        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().getMessage().contains("Full name is required"));
        verify(passengerService, never()).createPassenger(any());
    }

    @Test
    void testCreatePassenger_Fail_ServiceReturnsNull_TriggersNPE() {
        // Menguji service return null, yang memicu NPE di controller (menguji kode "as is")
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(passengerService.createPassenger(any(AddPassangerDTO.class))).thenReturn(null);

        // Controller akan mencoba memanggil .getMessage() pada objek null
        assertThrows(NullPointerException.class, () -> {
            passengerController.createPassenger(addPassangerDTO, bindingResult);
        });

        verify(passengerService, times(1)).createPassenger(addPassangerDTO);
    }

    // --- updatePassenger ---

    @Test
    void testUpdatePassenger_Success() {
        // Menguji skenario sukses update passenger
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(passengerService.updatePassenger(any(UpdatePassengerDTO.class))).thenReturn(passengerResponseDTO);

        ResponseEntity<BaseResponseDTO<PassengerResponseDTO>> response = passengerController.updatePassenger(updatePassengerDTO, bindingResult);

        assertNotNull(response);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(testUuid, response.getBody().getData().getId());
        assertEquals(passengerResponseDTO.getMessage(), response.getBody().getMessage());
        verify(passengerService, times(1)).updatePassenger(updatePassengerDTO);
    }

    @Test
    void testUpdatePassenger_Fail_ValidationErrors() {
        // Menguji update gagal karena validasi DTO
        when(bindingResult.hasFieldErrors()).thenReturn(true);
        when(bindingResult.getFieldErrors()).thenReturn(List.of(new FieldError("updatePassengerDTO", "fullName", "Full name is required")));

        ResponseEntity<BaseResponseDTO<PassengerResponseDTO>> response = passengerController.updatePassenger(updatePassengerDTO, bindingResult);

        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().getMessage().contains("Full name is required"));
        verify(passengerService, never()).updatePassenger(any());
    }

    @Test
    void testUpdatePassenger_Fail_ServiceReturnsNull_TriggersNPE() {
        // Menguji service return null, yang memicu NPE di controller (menguji kode "as is")
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(passengerService.updatePassenger(any(UpdatePassengerDTO.class))).thenReturn(null);

        // Controller akan mencoba memanggil .getMessage() pada objek null
        assertThrows(NullPointerException.class, () -> {
            passengerController.updatePassenger(updatePassengerDTO, bindingResult);
        });

        verify(passengerService, times(1)).updatePassenger(updatePassengerDTO);
    }

    // --- deletePassenger ---

    @Test
    void testDeletePassenger_Success() {
        // Menguji skenario sukses delete passenger
        passengerResponseDTO.setMessage("Passenger deleted successfully.");
        when(passengerService.deletePassenger(testUuid)).thenReturn(passengerResponseDTO);

        ResponseEntity<BaseResponseDTO<PassengerResponseDTO>> response = passengerController.deletePassenger(testUuid);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().getMessage().contains("deleted successfully"));
        verify(passengerService, times(1)).deletePassenger(testUuid);
    }

    @Test
    void testDeletePassenger_Fail_NotFound() {
        // Menguji delete gagal karena not found (service return null id)
        PassengerResponseDTO failResponse = PassengerResponseDTO.builder().id(null).message("Passenger not found").build();
        when(passengerService.deletePassenger(testUuid)).thenReturn(failResponse);

        ResponseEntity<BaseResponseDTO<PassengerResponseDTO>> response = passengerController.deletePassenger(testUuid);

        assertNotNull(response);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertNull(response.getBody().getData());
        assertEquals("Passenger not found", response.getBody().getMessage());
        verify(passengerService, times(1)).deletePassenger(testUuid);
    }

    @Test
    void testDeletePassenger_Fail_BadRequest() {
        // Menguji delete gagal karena bad request (misal: passenger in use)
        passengerResponseDTO.setMessage("Passenger has active bookings.");
        when(passengerService.deletePassenger(testUuid)).thenReturn(passengerResponseDTO);

        ResponseEntity<BaseResponseDTO<PassengerResponseDTO>> response = passengerController.deletePassenger(testUuid);

        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertNull(response.getBody().getData()); // Data tidak di-set
        assertEquals("Passenger has active bookings.", response.getBody().getMessage());
        verify(passengerService, times(1)).deletePassenger(testUuid);
    }

    @Test
    void testDeletePassenger_Fail_InternalServerError() {
        // Menguji delete gagal karena exception
        String exceptionMessage = "Database connection error";
        when(passengerService.deletePassenger(testUuid)).thenThrow(new RuntimeException(exceptionMessage));

        ResponseEntity<BaseResponseDTO<PassengerResponseDTO>> response = passengerController.deletePassenger(testUuid);

        assertNotNull(response);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertNull(response.getBody().getData());
        assertEquals("Error in server: " + exceptionMessage, response.getBody().getMessage());
        verify(passengerService, times(1)).deletePassenger(testUuid);
    }
}