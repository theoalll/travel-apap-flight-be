package apap.ti._5.flight_2306165660_be.controller.flight;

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
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class SeatControllerTest {

    @Mock
    private SeatService seatService;

    @Mock
    private BindingResult bindingResult;

    @InjectMocks
    private SeatController seatController;

    private SeatResponseDTO seatResponseDTO;
    private AddSeatDTO addSeatDTO;
    private UpdateSeatDTO updateSeatDTO;

    @BeforeEach
    void setUp() {
        seatResponseDTO = SeatResponseDTO.builder()
                .id(1)
                .seatCode("A1")
                .classFlightId(101)
                .isBooked(false)
                .message("Success")
                .build();

        addSeatDTO = AddSeatDTO.builder()
                .classflightId(101)
                .build();

        updateSeatDTO = UpdateSeatDTO.builder()
                .id(1)
                .classflightId(101)
                .build();
    }

    // ========================== GET SEATS AT FLIGHT ==========================

    @Test
    void testGetSeatsAtFlight_IsActiveNull_UseDefaultFalse() {
        String flightId = "FL-123";
        List<SeatResponseDTO> seats = new ArrayList<>();
        seats.add(seatResponseDTO);
        
        when(seatService.getSeatsAtFlight(flightId, "false")).thenReturn(seats);

        ResponseEntity<BaseResponseDTO<List<SeatResponseDTO>>> response = seatController.getSeatsAtFlight(flightId, null);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().getData().size());
        verify(seatService).getSeatsAtFlight(flightId, "false");
    }

    @Test
    void testGetSeatsAtFlight_IsActiveTrue() {
        String flightId = "FL-123";
        List<SeatResponseDTO> seats = new ArrayList<>();
        seats.add(seatResponseDTO);

        when(seatService.getSeatsAtFlight(flightId, "true")).thenReturn(seats);

        ResponseEntity<BaseResponseDTO<List<SeatResponseDTO>>> response = seatController.getSeatsAtFlight(flightId, "true");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(seatService).getSeatsAtFlight(flightId, "true");
    }

    @Test
    void testGetSeatsAtFlight_IsActiveFalse() {
        String flightId = "FL-123";
        List<SeatResponseDTO> seats = new ArrayList<>();
        seats.add(seatResponseDTO);

        when(seatService.getSeatsAtFlight(flightId, "false")).thenReturn(seats);

        ResponseEntity<BaseResponseDTO<List<SeatResponseDTO>>> response = seatController.getSeatsAtFlight(flightId, "false");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(seatService).getSeatsAtFlight(flightId, "false");
    }
    
    @Test
    void testGetSeatsAtFlight_SortsDataById() {
        String flightId = "FL-123";
        SeatResponseDTO seat1 = SeatResponseDTO.builder().id(2).build();
        SeatResponseDTO seat2 = SeatResponseDTO.builder().id(1).build();
        
        List<SeatResponseDTO> seats = new ArrayList<>();
        seats.add(seat1); // ID 2
        seats.add(seat2); // ID 1

        when(seatService.getSeatsAtFlight(flightId, "false")).thenReturn(seats);

        ResponseEntity<BaseResponseDTO<List<SeatResponseDTO>>> response = seatController.getSeatsAtFlight(flightId, null);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        List<SeatResponseDTO> data = response.getBody().getData();
        assertEquals(2, data.size());
        assertEquals(1, data.get(0).getId()); // Verifikasi terurut (1 dulu)
        assertEquals(2, data.get(1).getId()); // Verifikasi terurut (2 kemudian)
    }

    // ========================== CREATE SEAT ==========================

    @Test
    void testCreateSeat_Success() {
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(seatService.createSeat(any(AddSeatDTO.class))).thenReturn(seatResponseDTO);

        ResponseEntity<BaseResponseDTO<SeatResponseDTO>> response = seatController.createSeat(addSeatDTO, bindingResult);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(seatResponseDTO, response.getBody().getData());
        assertEquals("Success", response.getBody().getMessage());
    }

    @Test
    void testCreateSeat_ValidationError() {
        when(bindingResult.hasFieldErrors()).thenReturn(true);
        FieldError error = new FieldError("addSeatDTO", "classflightId", "Must not be null");
        when(bindingResult.getFieldErrors()).thenReturn(Collections.singletonList(error));

        ResponseEntity<BaseResponseDTO<SeatResponseDTO>> response = seatController.createSeat(addSeatDTO, bindingResult);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertTrue(response.getBody().getMessage().contains("Must not be null"));
        verify(seatService, never()).createSeat(any());
    }

    @Test
    void testCreateSeat_ServiceFailure_ReturnsBadRequest() {
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        // ID null menandakan gagal di service implementation
        SeatResponseDTO failureDTO = SeatResponseDTO.builder().id(null).message("Failed to create").build();
        when(seatService.createSeat(any(AddSeatDTO.class))).thenReturn(failureDTO);

        ResponseEntity<BaseResponseDTO<SeatResponseDTO>> response = seatController.createSeat(addSeatDTO, bindingResult);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Failed to create", response.getBody().getMessage());
    }

    // ========================== UPDATE SEAT ==========================

    @Test
    void testUpdateSeat_Success() {
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(seatService.updateSeat(any(UpdateSeatDTO.class))).thenReturn(seatResponseDTO);

        ResponseEntity<BaseResponseDTO<SeatResponseDTO>> response = seatController.updateSeat(updateSeatDTO, bindingResult);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(seatResponseDTO, response.getBody().getData());
    }

    @Test
    void testUpdateSeat_ValidationError() {
        when(bindingResult.hasFieldErrors()).thenReturn(true);
        FieldError error = new FieldError("updateSeatDTO", "id", "ID Required");
        when(bindingResult.getFieldErrors()).thenReturn(Collections.singletonList(error));

        ResponseEntity<BaseResponseDTO<SeatResponseDTO>> response = seatController.updateSeat(updateSeatDTO, bindingResult);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertTrue(response.getBody().getMessage().contains("ID Required"));
        verify(seatService, never()).updateSeat(any());
    }

    @Test
    void testUpdateSeat_NotFound() {
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        // Pesan mengandung "Seat with id" memicu 404
        SeatResponseDTO failureDTO = SeatResponseDTO.builder().id(null).message("Seat with id 1 is not found").build();
        when(seatService.updateSeat(any(UpdateSeatDTO.class))).thenReturn(failureDTO);

        ResponseEntity<BaseResponseDTO<SeatResponseDTO>> response = seatController.updateSeat(updateSeatDTO, bindingResult);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("Seat with id 1 is not found", response.getBody().getMessage());
    }

    @Test
    void testUpdateSeat_BadRequest_OtherError() {
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        // Pesan TIDAK mengandung "Seat with id" memicu 400
        SeatResponseDTO failureDTO = SeatResponseDTO.builder().id(null).message("Class flight not valid").build();
        when(seatService.updateSeat(any(UpdateSeatDTO.class))).thenReturn(failureDTO);

        ResponseEntity<BaseResponseDTO<SeatResponseDTO>> response = seatController.updateSeat(updateSeatDTO, bindingResult);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Class flight not valid", response.getBody().getMessage());
    }

    // ========================== DELETE SEAT ==========================

    @Test
    void testDeleteSeat_Success() {
        when(seatService.deleteSeat(1)).thenReturn(seatResponseDTO);

        ResponseEntity<BaseResponseDTO<SeatResponseDTO>> response = seatController.deleteSeat(1);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(seatResponseDTO, response.getBody().getData());
    }

    @Test
    void testDeleteSeat_NotFound() {
        SeatResponseDTO failureDTO = SeatResponseDTO.builder().id(null).message("Not found").build();
        when(seatService.deleteSeat(1)).thenReturn(failureDTO);

        ResponseEntity<BaseResponseDTO<SeatResponseDTO>> response = seatController.deleteSeat(1);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("Not found", response.getBody().getMessage());
    }

    @Test
    void testDeleteSeat_Exception() {
        String errorMessage = "Database Error";
        when(seatService.deleteSeat(1)).thenThrow(new RuntimeException(errorMessage));

        ResponseEntity<BaseResponseDTO<SeatResponseDTO>> response = seatController.deleteSeat(1);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertTrue(response.getBody().getMessage().contains("Error in server: " + errorMessage));
    }
}