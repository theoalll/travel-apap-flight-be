package apap.ti._5.flight_2306165660_be.controller.flight;

import apap.ti._5.flight_2306165660_be.dto.flight.request.airplane.AddAirplaneDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.request.airplane.UpdateAirplaneDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.response.AirlineResponseDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.response.AirplaneResponseDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.response.BaseResponseDTO;
import apap.ti._5.flight_2306165660_be.service.flight.AirlineService;
import apap.ti._5.flight_2306165660_be.service.flight.AirplaneService;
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
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AirplaneControllerTest {

    @Mock
    private AirplaneService airplaneService;

    @Mock
    private AirlineService airlineService;

    @Mock
    private BindingResult bindingResult;

    @InjectMocks
    private AirplaneController airplaneController;

    private AirplaneResponseDTO activeAirplane;
    private AirplaneResponseDTO inactiveAirplane;

    @BeforeEach
    void setUp() {
        activeAirplane = AirplaneResponseDTO.builder()
                .id("AP-001")
                .airlineId("AL-001")
                .airlineName("Garuda")
                .model("Boeing 737")
                .manufactureYear(2020)
                .status("Active")
                .message("Success")
                .build();

        inactiveAirplane = AirplaneResponseDTO.builder()
                .id("AP-002")
                .airlineId("AL-002")
                .airlineName("Lion")
                .model("Airbus A320")
                .manufactureYear(2019)
                .status("Inactive")
                .message("Success")
                .build();
    }

    // ========================== GET ALL AIRPLANES TESTS ==========================

    @Test
    void testGetAllAirplanes_NoParams_ShouldReturnActiveAirplanesByDefault() {
        when(airplaneService.getAllAirplanes()).thenReturn(Arrays.asList(activeAirplane, inactiveAirplane));

        ResponseEntity<BaseResponseDTO<List<AirplaneResponseDTO>>> response = 
                airplaneController.getAllAirplanes(null, null, null, null, null);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().getData().size());
        assertEquals("Active", response.getBody().getData().get(0).getStatus());
    }

    @Test
    void testGetAllAirplanes_IsActiveY_ShouldReturnActiveAirplanes() {
        when(airplaneService.getAllAirplanes()).thenReturn(Arrays.asList(activeAirplane, inactiveAirplane));

        ResponseEntity<BaseResponseDTO<List<AirplaneResponseDTO>>> response = 
                airplaneController.getAllAirplanes("y", null, null, null, null);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().getData().size());
        assertEquals("Active", response.getBody().getData().get(0).getStatus());
    }

    @Test
    void testGetAllAirplanes_IsActiveN_ShouldReturnInactiveAirplanes() {
        when(airplaneService.getAllAirplanes()).thenReturn(Arrays.asList(activeAirplane, inactiveAirplane));

        ResponseEntity<BaseResponseDTO<List<AirplaneResponseDTO>>> response = 
                airplaneController.getAllAirplanes("n", null, null, null, null);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().getData().size());
        assertEquals("Inactive", response.getBody().getData().get(0).getStatus());
    }

    @Test
    void testGetAllAirplanes_WithKeyword_ShouldFilterByIdOrAirlineOrModel() {
        when(airplaneService.getAllAirplanes()).thenReturn(Arrays.asList(activeAirplane, inactiveAirplane));

        // Keyword matches activeAirplane's Model ("Boeing")
        ResponseEntity<BaseResponseDTO<List<AirplaneResponseDTO>>> response = 
                airplaneController.getAllAirplanes(null, "Boeing", null, null, null);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().getData().size());
        assertEquals("Boeing 737", response.getBody().getData().get(0).getModel());
    }

    @Test
    void testGetAllAirplanes_WithSpecificFilters_ShouldFilterCorrectly() {
        when(airplaneService.getAllAirplanes()).thenReturn(Arrays.asList(activeAirplane));

        // Matches everything
        ResponseEntity<BaseResponseDTO<List<AirplaneResponseDTO>>> response = 
                airplaneController.getAllAirplanes(null, null, "AL-001", "Boeing", "2020");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().getData().size());

        // Mismatch Year
        response = airplaneController.getAllAirplanes(null, null, "AL-001", "Boeing", "2021");
        assertEquals(0, response.getBody().getData().size());
    }

    // ========================== SHOW CREATE AIRPLANE TESTS ==========================

    @Test
    void testShowCreateAirplane_ShouldReturnAirlineList() {
        List<AirlineResponseDTO> airlines = List.of(new AirlineResponseDTO());
        when(airlineService.getAllAirlines()).thenReturn(airlines);

        ResponseEntity<BaseResponseDTO<List<AirlineResponseDTO>>> response = 
                airplaneController.showCreateAirplane();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(airlines, response.getBody().getData());
        assertEquals("Airlines data retrieved successfully", response.getBody().getMessage());
    }

    // ========================== REVIVE AIRPLANE TESTS ==========================

    @Test
    void testReviveAirplane_Success_ShouldReturnCreated() {
        when(airplaneService.reviveAirplane("AP-002")).thenReturn(activeAirplane);

        ResponseEntity<BaseResponseDTO<AirplaneResponseDTO>> response = 
                airplaneController.reviveAirplane("AP-002");

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(activeAirplane, response.getBody().getData());
        assertEquals("Airplane revived successfully", response.getBody().getMessage());
    }

    @Test
    void testReviveAirplane_Failure_ShouldReturnBadRequest() {
        AirplaneResponseDTO failedResponse = AirplaneResponseDTO.builder()
                .id(null)
                .message("Failed to revive")
                .build();
        when(airplaneService.reviveAirplane("AP-999")).thenReturn(failedResponse);

        ResponseEntity<BaseResponseDTO<AirplaneResponseDTO>> response = 
                airplaneController.reviveAirplane("AP-999");

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNull(response.getBody().getData());
        assertEquals("Failed to revive", response.getBody().getMessage());
    }

    // ========================== CREATE AIRPLANE TESTS ==========================

    @Test
    void testCreateAirplane_ValidationError_ShouldReturnBadRequest() {
        when(bindingResult.hasFieldErrors()).thenReturn(true);
        FieldError fieldError = new FieldError("addAirplaneDTO", "model", "Model is required");
        when(bindingResult.getFieldErrors()).thenReturn(List.of(fieldError));

        AddAirplaneDTO request = new AddAirplaneDTO();
        ResponseEntity<BaseResponseDTO<AirplaneResponseDTO>> response = 
                airplaneController.createAirplane(request, bindingResult);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertTrue(response.getBody().getMessage().contains("Model is required"));
        verify(airplaneService, never()).createAirplane(any());
    }

    @Test
    void testCreateAirplane_ServiceFailure_ShouldReturnBadRequest() {
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        
        AirplaneResponseDTO failedResponse = AirplaneResponseDTO.builder().id(null).message("Failed").build();
        when(airplaneService.createAirplane(any())).thenReturn(failedResponse);

        ResponseEntity<BaseResponseDTO<AirplaneResponseDTO>> response = 
                airplaneController.createAirplane(new AddAirplaneDTO(), bindingResult);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Failed", response.getBody().getMessage());
    }

    @Test
    void testCreateAirplane_Success_ShouldReturnCreated() {
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(airplaneService.createAirplane(any())).thenReturn(activeAirplane);

        ResponseEntity<BaseResponseDTO<AirplaneResponseDTO>> response = 
                airplaneController.createAirplane(new AddAirplaneDTO(), bindingResult);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(activeAirplane, response.getBody().getData());
        assertEquals("Airplane created successfully", response.getBody().getMessage());
    }

    // ========================== UPDATE AIRPLANE TESTS ==========================

    @Test
    void testUpdateAirplane_ValidationError_ShouldReturnBadRequest() {
        when(bindingResult.hasFieldErrors()).thenReturn(true);
        FieldError fieldError = new FieldError("updateAirplaneDTO", "id", "ID is required");
        when(bindingResult.getFieldErrors()).thenReturn(List.of(fieldError));

        ResponseEntity<BaseResponseDTO<AirplaneResponseDTO>> response = 
                airplaneController.updateAirplane(new UpdateAirplaneDTO(), bindingResult);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertTrue(response.getBody().getMessage().contains("ID is required"));
        verify(airplaneService, never()).updateAirplane(any());
    }

    @Test
    void testUpdateAirplane_ServiceFailure_ShouldReturnBadRequest() {
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        
        AirplaneResponseDTO failedResponse = AirplaneResponseDTO.builder().id(null).message("Update Failed").build();
        when(airplaneService.updateAirplane(any())).thenReturn(failedResponse);

        ResponseEntity<BaseResponseDTO<AirplaneResponseDTO>> response = 
                airplaneController.updateAirplane(new UpdateAirplaneDTO(), bindingResult);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Update Failed", response.getBody().getMessage());
    }

    @Test
    void testUpdateAirplane_Success_ShouldReturnCreated() {
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(airplaneService.updateAirplane(any())).thenReturn(activeAirplane);

        ResponseEntity<BaseResponseDTO<AirplaneResponseDTO>> response = 
                airplaneController.updateAirplane(new UpdateAirplaneDTO(), bindingResult);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(activeAirplane, response.getBody().getData());
        assertEquals("Airplane updated successfully", response.getBody().getMessage());
    }

    // ========================== DELETE AIRPLANE TESTS ==========================

    @Test
    void testDeleteAirplane_NotFound_NullId_ShouldReturnNotFound() {
        AirplaneResponseDTO notFoundResponse = AirplaneResponseDTO.builder()
                .id(null)
                .status("Active")
                .message("Not found")
                .build();
        when(airplaneService.deleteAirplane("AP-999")).thenReturn(notFoundResponse);

        ResponseEntity<BaseResponseDTO<AirplaneResponseDTO>> response = 
                airplaneController.deleteAirplane("AP-999");

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("Not found", response.getBody().getMessage());
    }

    @Test
    void testDeleteAirplane_NotFound_InactiveStatus_ShouldReturnNotFound() {
        AirplaneResponseDTO inactiveResponse = AirplaneResponseDTO.builder()
                .id("AP-002")
                .status("Inactive")
                .message("Already inactive")
                .build();
        when(airplaneService.deleteAirplane("AP-002")).thenReturn(inactiveResponse);

        ResponseEntity<BaseResponseDTO<AirplaneResponseDTO>> response = 
                airplaneController.deleteAirplane("AP-002");

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("Already inactive", response.getBody().getMessage());
    }

    @Test
    void testDeleteAirplane_Success_ShouldReturnOk() {
        AirplaneResponseDTO successResponse = AirplaneResponseDTO.builder()
                .id("AP-001")
                .status("Active") // Status isn't inactive, ID isn't null
                .message("Airplane deleted successfully")
                .build();
        when(airplaneService.deleteAirplane("AP-001")).thenReturn(successResponse);

        ResponseEntity<BaseResponseDTO<AirplaneResponseDTO>> response = 
                airplaneController.deleteAirplane("AP-001");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(successResponse, response.getBody().getData());
    }

    @Test
    void testDeleteAirplane_BadRequest_ShouldReturnBadRequest() {
        // Case where ID exists, Status is not Inactive, but message is not "Airplane deleted successfully"
        // E.g., Airplane is in use
        AirplaneResponseDTO inUseResponse = AirplaneResponseDTO.builder()
                .id("AP-001")
                .status("Active")
                .message("Airplane is in use")
                .build();
        when(airplaneService.deleteAirplane("AP-001")).thenReturn(inUseResponse);

        ResponseEntity<BaseResponseDTO<AirplaneResponseDTO>> response = 
                airplaneController.deleteAirplane("AP-001");

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Airplane is in use", response.getBody().getMessage());
    }

    @Test
    void testDeleteAirplane_Exception_ShouldReturnInternalServerError() {
        when(airplaneService.deleteAirplane(anyString())).thenThrow(new RuntimeException("Database error"));

        ResponseEntity<BaseResponseDTO<AirplaneResponseDTO>> response = 
                airplaneController.deleteAirplane("AP-001");

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertTrue(response.getBody().getMessage().contains("Database error"));
    }
}