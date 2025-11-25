package apap.ti._5.flight_2306165660_be.controller;

import apap.ti._5.flight_2306165660_be.controller.flight.AirlineController;
import apap.ti._5.flight_2306165660_be.dto.flight.request.airline.AddUpdateAirlineDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.response.AirlineResponseDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.response.BaseResponseDTO;
import apap.ti._5.flight_2306165660_be.service.flight.AirlineService;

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
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AirlineControllerTest {

    @Mock
    private AirlineService airlineService;

    @Mock
    private BindingResult bindingResult;

    @InjectMocks
    private AirlineController airlineController;

    private AirlineResponseDTO airlineResponseDTO;
    private AddUpdateAirlineDTO addUpdateAirlineDTO;

    @BeforeEach
    void setUp() {
        // Data DTO dummy untuk request
        addUpdateAirlineDTO = AddUpdateAirlineDTO.builder()
                .id("GA")
                .name("Garuda Indonesia")
                .country("Indonesia")
                .build();

        // Data DTO dummy untuk response
        airlineResponseDTO = AirlineResponseDTO.builder()
                .id("GA")
                .name("Garuda Indonesia")
                .country("Indonesia")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    @Test
    void testGetAllAirlines_Success() {
        // Menguji endpoint getAllAirlines mengembalikan data dengan sukses
        when(airlineService.getAllAirlines()).thenReturn(List.of(airlineResponseDTO));

        ResponseEntity<BaseResponseDTO<List<AirlineResponseDTO>>> response = airlineController.getAllAirlines();

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().getData().size());
        assertEquals("Airlines data retrieved successfully", response.getBody().getMessage());
        verify(airlineService, times(1)).getAllAirlines();
    }

    @Test
    void testGetActiveAirlines_Success() {
        // Menguji endpoint getActiveAirlines mengembalikan data dengan sukses
        when(airlineService.getActiveAirlines()).thenReturn(List.of(airlineResponseDTO));

        ResponseEntity<BaseResponseDTO<List<AirlineResponseDTO>>> response = airlineController.getActiveAirlines();

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().getData().size());
        assertEquals("Airlines data retrieved successfully", response.getBody().getMessage());
        verify(airlineService, times(1)).getActiveAirlines();
    }

    @Test
    void testCreateAirline_Success() {
        // Menguji skenario sukses create airline
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(airlineService.createAirline(any(AddUpdateAirlineDTO.class))).thenReturn(airlineResponseDTO);

        ResponseEntity<BaseResponseDTO<AirlineResponseDTO>> response = airlineController.createAirline(addUpdateAirlineDTO, bindingResult);

        assertNotNull(response);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(airlineResponseDTO, response.getBody().getData());
        assertEquals("Airline created successfully", response.getBody().getMessage());
        verify(airlineService, times(1)).createAirline(addUpdateAirlineDTO);
    }

    @Test
    void testCreateAirline_Fail_ValidationErrors() {
        // Menguji create airline gagal karena validasi DTO
        when(bindingResult.hasFieldErrors()).thenReturn(true);
        when(bindingResult.getFieldErrors()).thenReturn(List.of(new FieldError("addUpdateAirlineDTO", "id", "ID must be 2-3 chars")));

        ResponseEntity<BaseResponseDTO<AirlineResponseDTO>> response = airlineController.createAirline(addUpdateAirlineDTO, bindingResult);

        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().getMessage().contains("ID must be 2-3 chars"));
        verify(airlineService, never()).createAirline(any());
    }

    @Test
    void testCreateAirline_Fail_ServiceReturnsNull() {
        // Menguji create airline gagal karena service (misal: ID sudah ada)
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(airlineService.createAirline(any(AddUpdateAirlineDTO.class))).thenReturn(null);

        ResponseEntity<BaseResponseDTO<AirlineResponseDTO>> response = airlineController.createAirline(addUpdateAirlineDTO, bindingResult);

        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Failed to create airline. Airline with id " + addUpdateAirlineDTO.getId() + " already exists.", response.getBody().getMessage());
        verify(airlineService, times(1)).createAirline(addUpdateAirlineDTO);
    }

    @Test
    void testUpdateAirline_Success() {
        // Menguji skenario sukses update airline
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(airlineService.updateAirline(any(AddUpdateAirlineDTO.class))).thenReturn(airlineResponseDTO);

        ResponseEntity<BaseResponseDTO<AirlineResponseDTO>> response = airlineController.updateAirline(addUpdateAirlineDTO, bindingResult);

        assertNotNull(response);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(airlineResponseDTO, response.getBody().getData());
        assertEquals("Airline updated successfully", response.getBody().getMessage());
        verify(airlineService, times(1)).updateAirline(addUpdateAirlineDTO);
    }

    @Test
    void testUpdateAirline_Fail_ValidationErrors() {
        // Menguji update airline gagal karena validasi DTO
        when(bindingResult.hasFieldErrors()).thenReturn(true);
        when(bindingResult.getFieldErrors()).thenReturn(List.of(new FieldError("addUpdateAirlineDTO", "name", "Name is required")));

        ResponseEntity<BaseResponseDTO<AirlineResponseDTO>> response = airlineController.updateAirline(addUpdateAirlineDTO, bindingResult);

        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().getMessage().contains("Name is required"));
        verify(airlineService, never()).updateAirline(any());
    }

    @Test
    void testUpdateAirline_Fail_ServiceReturnsNull() {
        // Menguji update airline gagal karena service (misal: ID tidak ditemukan)
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(airlineService.updateAirline(any(AddUpdateAirlineDTO.class))).thenReturn(null);

        ResponseEntity<BaseResponseDTO<AirlineResponseDTO>> response = airlineController.updateAirline(addUpdateAirlineDTO, bindingResult);

        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Failed to update airline. Airline with ID " + addUpdateAirlineDTO.getId() + " does not exists.", response.getBody().getMessage());
        verify(airlineService, times(1)).updateAirline(addUpdateAirlineDTO);
    }

    @Test
    void testDeleteAirline_Success() {
        // Menguji skenario sukses delete airline
        String airlineId = "GA";
        when(airlineService.deleteAirline(airlineId)).thenReturn(airlineResponseDTO);

        ResponseEntity<BaseResponseDTO<AirlineResponseDTO>> response = airlineController.deleteAirline(airlineId);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(airlineResponseDTO, response.getBody().getData());
        assertEquals("Airline deleted successfully", response.getBody().getMessage());
        verify(airlineService, times(1)).deleteAirline(airlineId);
    }

    @Test
    void testDeleteAirline_Fail_NotFound() {
        // Menguji delete airline gagal karena service (ID tidak ditemukan)
        String airlineId = "XX";
        when(airlineService.deleteAirline(airlineId)).thenReturn(null);

        ResponseEntity<BaseResponseDTO<AirlineResponseDTO>> response = airlineController.deleteAirline(airlineId);

        assertNotNull(response);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertNull(response.getBody().getData());
        assertEquals("Failed to delete airline. Airline with ID " + airlineId + " does not exists.", response.getBody().getMessage());
        verify(airlineService, times(1)).deleteAirline(airlineId);
    }

    @Test
    void testDeleteAirline_Fail_InternalServerError() {
        // Menguji delete airline gagal karena exception internal
        String airlineId = "GA";
        String exceptionMessage = "Database connection failed";
        when(airlineService.deleteAirline(airlineId)).thenThrow(new RuntimeException(exceptionMessage));

        ResponseEntity<BaseResponseDTO<AirlineResponseDTO>> response = airlineController.deleteAirline(airlineId);

        assertNotNull(response);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertNull(response.getBody().getData());
        assertEquals("Error in server: " + exceptionMessage, response.getBody().getMessage());
        verify(airlineService, times(1)).deleteAirline(airlineId);
    }
}