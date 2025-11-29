package apap.ti._5.flight_2306165660_be.controller.flight;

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
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AirlineControllerTest {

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
        airlineResponseDTO = AirlineResponseDTO.builder()
                .id("GA")
                .name("Garuda Indonesia")
                .country("Indonesia")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        addUpdateAirlineDTO = AddUpdateAirlineDTO.builder()
                .id("GA")
                .name("Garuda Indonesia")
                .country("Indonesia")
                .build();
    }

    // ========================== GET ALL AIRLINES ==========================

    @Test
    void testGetAllAirlines_Success() {
        // Arrange
        List<AirlineResponseDTO> airlineList = new ArrayList<>();
        airlineList.add(airlineResponseDTO);
        when(airlineService.getActiveAirlines()).thenReturn(airlineList);

        // Act
        ResponseEntity<BaseResponseDTO<List<AirlineResponseDTO>>> response = airlineController.getAllAirlines();

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(HttpStatus.OK.value(), response.getBody().getStatus());
        assertEquals("Airlines data retrieved successfully", response.getBody().getMessage());
        assertEquals(1, response.getBody().getData().size());
        assertEquals(airlineResponseDTO.getId(), response.getBody().getData().get(0).getId());
        verify(airlineService, times(1)).getActiveAirlines();
    }

    // ========================== GET ACTIVE AIRLINES ==========================

    @Test
    void testGetActiveAirlines_Success() {
        // Arrange
        List<AirlineResponseDTO> airlineList = new ArrayList<>();
        airlineList.add(airlineResponseDTO);
        when(airlineService.getActiveAirlines()).thenReturn(airlineList);

        // Act
        ResponseEntity<BaseResponseDTO<List<AirlineResponseDTO>>> response = airlineController.getActiveAirlines();

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(airlineList, response.getBody().getData());
        verify(airlineService, times(1)).getActiveAirlines();
    }

    // ========================== CREATE AIRLINE ==========================

    @Test
    void testCreateAirline_Success() {
        // Arrange
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(airlineService.createAirline(any(AddUpdateAirlineDTO.class))).thenReturn(airlineResponseDTO);

        // Act
        ResponseEntity<BaseResponseDTO<AirlineResponseDTO>> response = airlineController.createAirline(addUpdateAirlineDTO, bindingResult);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(HttpStatus.CREATED.value(), response.getBody().getStatus());
        assertEquals("Airline created successfully", response.getBody().getMessage());
        assertEquals(airlineResponseDTO, response.getBody().getData());
    }

    @Test
    void testCreateAirline_ValidationError() {
        // Arrange
        when(bindingResult.hasFieldErrors()).thenReturn(true);
        FieldError fieldError = new FieldError("addUpdateAirlineDTO", "name", "Airline name is required");
        when(bindingResult.getFieldErrors()).thenReturn(Collections.singletonList(fieldError));

        // Act
        ResponseEntity<BaseResponseDTO<AirlineResponseDTO>> response = airlineController.createAirline(addUpdateAirlineDTO, bindingResult);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(HttpStatus.BAD_REQUEST.value(), response.getBody().getStatus());
        assertTrue(response.getBody().getMessage().contains("Airline name is required"));
        verify(airlineService, never()).createAirline(any());
    }

    @Test
    void testCreateAirline_AlreadyExists_ReturnsNull() {
        // Arrange
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(airlineService.createAirline(any(AddUpdateAirlineDTO.class))).thenReturn(null);

        // Act
        ResponseEntity<BaseResponseDTO<AirlineResponseDTO>> response = airlineController.createAirline(addUpdateAirlineDTO, bindingResult);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(HttpStatus.BAD_REQUEST.value(), response.getBody().getStatus());
        assertTrue(response.getBody().getMessage().contains("Failed to create airline. Airline with id " + addUpdateAirlineDTO.getId() + " already exists."));
    }

    // ========================== UPDATE AIRLINE ==========================

    @Test
    void testUpdateAirline_Success() {
        // Arrange
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(airlineService.updateAirline(any(AddUpdateAirlineDTO.class))).thenReturn(airlineResponseDTO);

        // Act
        ResponseEntity<BaseResponseDTO<AirlineResponseDTO>> response = airlineController.updateAirline(addUpdateAirlineDTO, bindingResult);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(HttpStatus.CREATED.value(), response.getBody().getStatus());
        assertEquals("Airline updated successfully", response.getBody().getMessage());
        assertEquals(airlineResponseDTO, response.getBody().getData());
    }

    @Test
    void testUpdateAirline_ValidationError() {
        // Arrange
        when(bindingResult.hasFieldErrors()).thenReturn(true);
        FieldError fieldError = new FieldError("addUpdateAirlineDTO", "id", "Airline ID is required");
        when(bindingResult.getFieldErrors()).thenReturn(Collections.singletonList(fieldError));

        // Act
        ResponseEntity<BaseResponseDTO<AirlineResponseDTO>> response = airlineController.updateAirline(addUpdateAirlineDTO, bindingResult);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals(HttpStatus.BAD_REQUEST.value(), response.getBody().getStatus());
        assertTrue(response.getBody().getMessage().contains("Airline ID is required"));
        verify(airlineService, never()).updateAirline(any());
    }

    @Test
    void testUpdateAirline_NotFound_ReturnsNull() {
        // Arrange
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(airlineService.updateAirline(any(AddUpdateAirlineDTO.class))).thenReturn(null);

        // Act
        ResponseEntity<BaseResponseDTO<AirlineResponseDTO>> response = airlineController.updateAirline(addUpdateAirlineDTO, bindingResult);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals(HttpStatus.BAD_REQUEST.value(), response.getBody().getStatus());
        assertTrue(response.getBody().getMessage().contains("Failed to update airline. Airline with ID " + addUpdateAirlineDTO.getId() + " does not exists."));
    }

    // ========================== DELETE AIRLINE ==========================

    @Test
    void testDeleteAirline_Success() {
        // Arrange
        String airlineId = "GA";
        when(airlineService.deleteAirline(airlineId)).thenReturn(airlineResponseDTO);

        // Act
        ResponseEntity<BaseResponseDTO<AirlineResponseDTO>> response = airlineController.deleteAirline(airlineId);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(HttpStatus.OK.value(), response.getBody().getStatus());
        assertEquals("Airline deleted successfully", response.getBody().getMessage());
        assertEquals(airlineResponseDTO, response.getBody().getData());
    }

    @Test
    void testDeleteAirline_NotFound() {
        // Arrange
        String airlineId = "XX";
        when(airlineService.deleteAirline(airlineId)).thenReturn(null);

        // Act
        ResponseEntity<BaseResponseDTO<AirlineResponseDTO>> response = airlineController.deleteAirline(airlineId);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(HttpStatus.NOT_FOUND.value(), response.getBody().getStatus());
        assertTrue(response.getBody().getMessage().contains("Failed to delete airline. Airline with ID " + airlineId + " does not exists."));
    }

    @Test
    void testDeleteAirline_Exception() {
        // Arrange
        String airlineId = "GA";
        String errorMessage = "Database connection failed";
        when(airlineService.deleteAirline(airlineId)).thenThrow(new RuntimeException(errorMessage));

        // Act
        ResponseEntity<BaseResponseDTO<AirlineResponseDTO>> response = airlineController.deleteAirline(airlineId);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.value(), response.getBody().getStatus());
        assertTrue(response.getBody().getMessage().contains("Error in server: " + errorMessage));
    }
}