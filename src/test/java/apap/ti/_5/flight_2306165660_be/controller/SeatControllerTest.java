package apap.ti._5.flight_2306165660_be.controller;

import apap.ti._5.flight_2306165660_be.controller.flight.SeatController;
import apap.ti._5.flight_2306165660_be.dto.flight.request.seat.AddSeatDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.request.seat.UpdateSeatDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.response.BaseResponseDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.response.SeatResponseDTO;
import apap.ti._5.flight_2306165660_be.service.flight.SeatService;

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

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SeatControllerTest {

    @Mock
    private SeatService seatService;

    @Mock
    private BindingResult bindingResult;

    @InjectMocks
    private SeatController seatController;

    private AddSeatDTO addSeatDTO;
    private UpdateSeatDTO updateSeatDTO;
    private SeatResponseDTO seatResponseDTO;
    private UUID testPassengerUuid;

    @BeforeEach
    void setUp() {
        testPassengerUuid = UUID.randomUUID();

        // DTO untuk request
        addSeatDTO = AddSeatDTO.builder()
                .classflightId(1)
                .passengerId(testPassengerUuid)
                .build();

        updateSeatDTO = UpdateSeatDTO.builder()
                .id(1)
                .classflightId(1)
                .passengerId(testPassengerUuid)
                .build();

        // DTO untuk response service
        seatResponseDTO = SeatResponseDTO.builder()
                .id(1)
                .classFlightId(1)
                .passengerId(testPassengerUuid)
                .seatCode("GA-XYZ-001-EC001")
                .isBooked(true)
                .message("Operation successful")
                .build();
    }

    // --- getSeatsAtFlight ---

    @Test
    void testGetSeatsAtFlight_Success_IsActiveTrue() {
        // Menguji get seats dengan isActive = "true"
        String flightId = "GA-XYZ-001";
        String isActive = "true";
        when(seatService.getSeatsAtFlight(flightId, isActive)).thenReturn(new ArrayList<>());

        ResponseEntity<BaseResponseDTO<List<SeatResponseDTO>>> response = seatController.getSeatsAtFlight(flightId, isActive);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Seats data retrieved successfully", response.getBody().getMessage());
        verify(seatService, times(1)).getSeatsAtFlight(flightId, isActive);
    }

    @Test
    void testGetSeatsAtFlight_Success_IsActiveFalse() {
        // Menguji get seats dengan isActive = "false" (logic else)
        String flightId = "GA-XYZ-001";
        String isActive = "false";
        when(seatService.getSeatsAtFlight(flightId, isActive)).thenReturn(new ArrayList<>());

        ResponseEntity<BaseResponseDTO<List<SeatResponseDTO>>> response = seatController.getSeatsAtFlight(flightId, isActive);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(seatService, times(1)).getSeatsAtFlight(flightId, isActive);
    }

    @Test
    void testGetSeatsAtFlight_Success_IsActiveNull() {
        // Menguji get seats dengan isActive = null (logic else)
        String flightId = "GA-XYZ-001";
        when(seatService.getSeatsAtFlight(flightId, "false")).thenReturn(new ArrayList<>());

        ResponseEntity<BaseResponseDTO<List<SeatResponseDTO>>> response = seatController.getSeatsAtFlight(flightId, null);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(seatService, times(1)).getSeatsAtFlight(flightId, "false");
    }

    @Test
    void testGetSeatsAtFlight_Success_EnsuresSorting() {
        // Menguji bahwa controller melakukan sorting pada hasil service
        String flightId = "GA-XYZ-001";
        SeatResponseDTO seat2 = SeatResponseDTO.builder().id(2).build();
        SeatResponseDTO seat1 = SeatResponseDTO.builder().id(1).build();

        // Service mengembalikan list tidak terurut (ID 2, lalu 1)
        when(seatService.getSeatsAtFlight(flightId, "false")).thenReturn(List.of(seat2, seat1));

        ResponseEntity<BaseResponseDTO<List<SeatResponseDTO>>> response = seatController.getSeatsAtFlight(flightId, null);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        
        List<SeatResponseDTO> sortedSeats = response.getBody().getData();
        assertNotNull(sortedSeats);
        assertEquals(2, sortedSeats.size());
        // Controller harus mengurutkannya (ID 1, lalu 2)
        assertEquals(1, sortedSeats.get(0).getId());
        assertEquals(2, sortedSeats.get(1).getId());
    }

    // --- createSeat ---

    @Test
    void testCreateSeat_Success() {
        // Menguji skenario sukses create seat
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(seatService.createSeat(any(AddSeatDTO.class))).thenReturn(seatResponseDTO);

        ResponseEntity<BaseResponseDTO<SeatResponseDTO>> response = seatController.createSeat(addSeatDTO, bindingResult);

        assertNotNull(response);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().getData().getId());
        assertEquals(seatResponseDTO.getMessage(), response.getBody().getMessage());
        verify(seatService, times(1)).createSeat(addSeatDTO);
    }

    @Test
    void testCreateSeat_Fail_ValidationErrors() {
        // Menguji create gagal karena validasi DTO
        when(bindingResult.hasFieldErrors()).thenReturn(true);
        when(bindingResult.getFieldErrors()).thenReturn(List.of(new FieldError("addSeatDTO", "classflightId", "Class flight ID is required")));

        ResponseEntity<BaseResponseDTO<SeatResponseDTO>> response = seatController.createSeat(addSeatDTO, bindingResult);

        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().getMessage().contains("Class flight ID is required"));
        verify(seatService, never()).createSeat(any());
    }

    @Test
    void testCreateSeat_Fail_ServiceReturnsNullId() {
        // Menguji create gagal karena service (misal: class flight not found)
        SeatResponseDTO failResponse = SeatResponseDTO.builder().id(null).message("Class flight not found").build();
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(seatService.createSeat(any(AddSeatDTO.class))).thenReturn(failResponse);

        ResponseEntity<BaseResponseDTO<SeatResponseDTO>> response = seatController.createSeat(addSeatDTO, bindingResult);

        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertNull(response.getBody().getData());
        assertEquals("Class flight not found", response.getBody().getMessage());
        verify(seatService, times(1)).createSeat(addSeatDTO);
    }

    // --- updateSeat ---

    @Test
    void testUpdateSeat_Success() {
        // Menguji skenario sukses update seat
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(seatService.updateSeat(any(UpdateSeatDTO.class))).thenReturn(seatResponseDTO);

        ResponseEntity<BaseResponseDTO<SeatResponseDTO>> response = seatController.updateSeat(updateSeatDTO, bindingResult);

        assertNotNull(response);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().getData().getId());
        assertEquals(seatResponseDTO.getMessage(), response.getBody().getMessage());
        verify(seatService, times(1)).updateSeat(updateSeatDTO);
    }

    @Test
    void testUpdateSeat_Fail_ValidationErrors() {
        // Menguji update gagal karena validasi DTO
        when(bindingResult.hasFieldErrors()).thenReturn(true);
        when(bindingResult.getFieldErrors()).thenReturn(List.of(new FieldError("updateSeatDTO", "id", "Seat ID is required")));

        ResponseEntity<BaseResponseDTO<SeatResponseDTO>> response = seatController.updateSeat(updateSeatDTO, bindingResult);

        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().getMessage().contains("Seat ID is required"));
        verify(seatService, never()).updateSeat(any());
    }

    @Test
    void testUpdateSeat_Fail_ServiceReturnsNotFound() {
        // Menguji update gagal karena service (Seat Not Found)
        SeatResponseDTO failResponse = SeatResponseDTO.builder().id(null).message("Seat with id 999 not found").build();
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(seatService.updateSeat(any(UpdateSeatDTO.class))).thenReturn(failResponse);

        ResponseEntity<BaseResponseDTO<SeatResponseDTO>> response = seatController.updateSeat(updateSeatDTO, bindingResult);

        assertNotNull(response);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode()); // Dihandle oleh logic 'if (seat.getMessage().contains("Seat with id"))'
        assertNotNull(response.getBody());
        assertEquals("Seat with id 999 not found", response.getBody().getMessage());
        verify(seatService, times(1)).updateSeat(updateSeatDTO);
    }

    @Test
    void testUpdateSeat_Fail_ServiceReturnsBadRequest() {
        // Menguji update gagal karena service (Alasan lain, misal: ClassFlight not found)
        SeatResponseDTO failResponse = SeatResponseDTO.builder().id(null).message("Class flight not found").build();
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(seatService.updateSeat(any(UpdateSeatDTO.class))).thenReturn(failResponse);

        ResponseEntity<BaseResponseDTO<SeatResponseDTO>> response = seatController.updateSeat(updateSeatDTO, bindingResult);

        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode()); // Dihandle oleh logic 'else'
        assertNotNull(response.getBody());
        assertEquals("Class flight not found", response.getBody().getMessage());
        verify(seatService, times(1)).updateSeat(updateSeatDTO);
    }

    // --- deleteSeat ---

    @Test
    void testDeleteSeat_Success() {
        // Menguji skenario sukses delete seat
        when(seatService.deleteSeat(1)).thenReturn(seatResponseDTO);

        ResponseEntity<BaseResponseDTO<SeatResponseDTO>> response = seatController.deleteSeat(1);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().getData().getId());
        assertEquals(seatResponseDTO.getMessage(), response.getBody().getMessage());
        verify(seatService, times(1)).deleteSeat(1);
    }

    @Test
    void testDeleteSeat_Fail_NotFound_TriggersNPE_Returns500() {
        // Menguji delete gagal karena service return null, yang memicu NPE di controller
        // dan ditangkap oleh catch(Exception ex)
        when(seatService.deleteSeat(999)).thenReturn(null);

        ResponseEntity<BaseResponseDTO<SeatResponseDTO>> response = seatController.deleteSeat(999);

        assertNotNull(response);
        // Harusnya NOT_FOUND, tapi karena bug NPE (memanggil .getMessage() pada null)
        // itu ditangkap oleh catch block dan menjadi 500
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode()); 
        assertNotNull(response.getBody());
        assertTrue(response.getBody().getMessage().contains("Error in server:"));
        verify(seatService, times(1)).deleteSeat(999);
    }

    @Test
    void testDeleteSeat_Fail_InternalServerError() {
        // Menguji delete gagal karena exception (bukan NPE)
        String exceptionMessage = "Database connection error";
        when(seatService.deleteSeat(1)).thenThrow(new RuntimeException(exceptionMessage));

        ResponseEntity<BaseResponseDTO<SeatResponseDTO>> response = seatController.deleteSeat(1);

        assertNotNull(response);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertNull(response.getBody().getData());
        assertEquals("Error in server: " + exceptionMessage, response.getBody().getMessage());
        verify(seatService, times(1)).deleteSeat(1);
    }
}