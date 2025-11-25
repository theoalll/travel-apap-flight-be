package apap.ti._5.flight_2306165660_be.controller;

import apap.ti._5.flight_2306165660_be.controller.flight.AirplaneController;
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

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AirplaneControllerTest {

    @Mock
    private AirlineService airlineService;

    @Mock
    private AirplaneService airplaneService;

    @Mock
    private BindingResult bindingResult;

    @InjectMocks
    private AirplaneController airplaneController;

    private AddAirplaneDTO addAirplaneDTO;
    private UpdateAirplaneDTO updateAirplaneDTO;
    private AirplaneResponseDTO airplaneResponseDTO_GA_XYZ, airplaneResponseDTO_SQ_ABC, airplaneResponseDTO_GA_DEF;
    private AirlineResponseDTO airlineResponseDTO;

    @BeforeEach
    void setUp() {
        // DTO untuk request
        addAirplaneDTO = AddAirplaneDTO.builder()
                .airlineId("GA")
                .model("Boeing 737")
                .seatCapacity(200)
                .manufactureYear(2020)
                .build();

        updateAirplaneDTO = UpdateAirplaneDTO.builder()
                .id("GA-XYZ")
                .airlineId("GA")
                .model("Boeing 737-800")
                .seatCapacity(210)
                .manufactureYear(2020)
                .build();

        // DTO untuk response (digunakan oleh mock service)
        airplaneResponseDTO_GA_XYZ = AirplaneResponseDTO.builder()
                .id("GA-XYZ")
                .airlineId("GA")
                .model("Boeing 737")
                .manufactureYear(2020)
                .status("Active")
                .build();

        airplaneResponseDTO_SQ_ABC = AirplaneResponseDTO.builder()
                .id("SQ-ABC")
                .airlineId("SQ")
                .model("Airbus A350")
                .manufactureYear(2018)
                .status("Inactive")
                .build();
        
        airplaneResponseDTO_GA_DEF = AirplaneResponseDTO.builder()
                .id("GA-DEF")
                .airlineId("GA")
                .model("Boeing 777")
                .manufactureYear(2019)
                .status("Active")
                .build();

        airlineResponseDTO = AirlineResponseDTO.builder().id("GA").name("Garuda Indonesia").build();
    }

    // --- getAllAirplanes ---

    @Test
    void testGetAllAirplanes_Success_NoFilter() {
        // Menguji get all airplanes tanpa filter
        List<AirplaneResponseDTO> allAirplanes = List.of(airplaneResponseDTO_GA_XYZ, airplaneResponseDTO_SQ_ABC);
        when(airplaneService.getAllAirplanes()).thenReturn(allAirplanes);

        ResponseEntity<BaseResponseDTO<List<AirplaneResponseDTO>>> response = airplaneController.getAllAirplanes(null, null, null, null, null);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(2, response.getBody().getData().size());
        assertEquals("Airplanes data retrieved successfully", response.getBody().getMessage());
        verify(airplaneService, times(1)).getAllAirplanes();
    }

    @Test
    void testGetAllAirplanes_Success_WithAllFilters() {
        // Menguji logika filtering internal di dalam controller
        List<AirplaneResponseDTO> allAirplanes = List.of(airplaneResponseDTO_GA_XYZ, airplaneResponseDTO_SQ_ABC, airplaneResponseDTO_GA_DEF);
        when(airplaneService.getAllAirplanes()).thenReturn(allAirplanes);

        // Skenario 1: Filter 'isActive=y' (Harus mengembalikan GA-XYZ dan GA-DEF)
        ResponseEntity<BaseResponseDTO<List<AirplaneResponseDTO>>> responseActive = airplaneController.getAllAirplanes("y", null, null, null, null);
        assertEquals(2, responseActive.getBody().getData().size());
        assertTrue(responseActive.getBody().getData().stream().allMatch(a -> a.getStatus().equals("Active")));
        
        // Skenario 2: Filter 'isActive=n' (Harus mengembalikan SQ-ABC)
        ResponseEntity<BaseResponseDTO<List<AirplaneResponseDTO>>> responseInactive = airplaneController.getAllAirplanes("n", null, null, null, null);
        assertEquals(1, responseInactive.getBody().getData().size());
        assertEquals("SQ-ABC", responseInactive.getBody().getData().get(0).getId());

        // Skenario 3: Filter keyword="GA-" (Harus mengembalikan GA-XYZ dan GA-DEF)
        ResponseEntity<BaseResponseDTO<List<AirplaneResponseDTO>>> responseKeyword = airplaneController.getAllAirplanes(null, "GA-", null, null, null);
        assertEquals(2, responseKeyword.getBody().getData().size());

        // Skenario 4: Filter airline="GA" (Harus mengembalikan GA-XYZ dan GA-DEF)
        ResponseEntity<BaseResponseDTO<List<AirplaneResponseDTO>>> responseAirline = airplaneController.getAllAirplanes(null, null, "GA", null, null);
        assertEquals(2, responseAirline.getBody().getData().size());

        // Skenario 5: Filter model="Boeing" (Harus mengembalikan GA-XYZ dan GA-DEF)
        ResponseEntity<BaseResponseDTO<List<AirplaneResponseDTO>>> responseModel = airplaneController.getAllAirplanes(null, null, null, "Boeing", null);
        assertEquals(2, responseModel.getBody().getData().size());
        
        // Skenario 6: Filter year="2018" (Harus mengembalikan SQ-ABC)
        ResponseEntity<BaseResponseDTO<List<AirplaneResponseDTO>>> responseYear = airplaneController.getAllAirplanes(null, null, null, null, "2018");
        assertEquals(1, responseYear.getBody().getData().size());
        assertEquals("SQ-ABC", responseYear.getBody().getData().get(0).getId());

        // Skenario 7: Filter gabungan (isActive=y, airline=GA, model=777, year=2019) -> Harus dapat GA-DEF
        ResponseEntity<BaseResponseDTO<List<AirplaneResponseDTO>>> responseCombined = airplaneController.getAllAirplanes("y", null, "GA", "777", "2019");
        assertEquals(1, responseCombined.getBody().getData().size());
        assertEquals("GA-DEF", responseCombined.getBody().getData().get(0).getId());
    }

    // --- showCreateAirplane ---

    @Test
    void testShowCreateAirplane_Success() {
        // Menguji get all airlines untuk form create
        when(airlineService.getAllAirlines()).thenReturn(List.of(airlineResponseDTO));

        ResponseEntity<BaseResponseDTO<List<AirlineResponseDTO>>> response = airplaneController.showCreateAirplane();

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().getData().size());
        assertEquals("Airlines data retrieved successfully", response.getBody().getMessage());
        verify(airlineService, times(1)).getAllAirlines();
    }

    // --- reviveAirplane ---

    @Test
    void testReviveAirplane_Success() {
        // Menguji skenario sukses revive airplane
        when(airplaneService.reviveAirplane("SQ-ABC")).thenReturn(airplaneResponseDTO_SQ_ABC);

        ResponseEntity<BaseResponseDTO<AirplaneResponseDTO>> response = airplaneController.reviveAirplane("SQ-ABC");

        assertNotNull(response);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("SQ-ABC", response.getBody().getData().getId());
        assertEquals("Airplane revived successfully", response.getBody().getMessage());
        verify(airplaneService, times(1)).reviveAirplane("SQ-ABC");
    }

    @Test
    void testReviveAirplane_Fail_ServiceReturnsNullId() {
        // Menguji skenario gagal (misal: not found) saat revive
        AirplaneResponseDTO failResponse = AirplaneResponseDTO.builder().id(null).message("Airplane not found").build();
        when(airplaneService.reviveAirplane("XX-XXX")).thenReturn(failResponse);

        ResponseEntity<BaseResponseDTO<AirplaneResponseDTO>> response = airplaneController.reviveAirplane("XX-XXX");

        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertNull(response.getBody().getData());
        assertEquals("Airplane not found", response.getBody().getMessage());
        verify(airplaneService, times(1)).reviveAirplane("XX-XXX");
    }

    // --- createAirplane ---

    @Test
    void testCreateAirplane_Success() {
        // Menguji skenario sukses create airplane
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(airplaneService.createAirplane(any(AddAirplaneDTO.class))).thenReturn(airplaneResponseDTO_GA_XYZ);

        ResponseEntity<BaseResponseDTO<AirplaneResponseDTO>> response = airplaneController.createAirplane(addAirplaneDTO, bindingResult);

        assertNotNull(response);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("GA-XYZ", response.getBody().getData().getId());
        assertEquals("Airplane created successfully", response.getBody().getMessage());
        verify(airplaneService, times(1)).createAirplane(addAirplaneDTO);
    }

    @Test
    void testCreateAirplane_Fail_ValidationErrors() {
        // Menguji create gagal karena validasi DTO
        when(bindingResult.hasFieldErrors()).thenReturn(true);
        when(bindingResult.getFieldErrors()).thenReturn(List.of(new FieldError("addAirplaneDTO", "model", "Model is required")));

        ResponseEntity<BaseResponseDTO<AirplaneResponseDTO>> response = airplaneController.createAirplane(addAirplaneDTO, bindingResult);

        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().getMessage().contains("Model is required"));
        verify(airplaneService, never()).createAirplane(any());
    }

    @Test
    void testCreateAirplane_Fail_ServiceReturnsNullId() {
        // Menguji create gagal karena service (misal: airline not found)
        AirplaneResponseDTO failResponse = AirplaneResponseDTO.builder().id(null).message("Airline not found").build();
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(airplaneService.createAirplane(any(AddAirplaneDTO.class))).thenReturn(failResponse);

        ResponseEntity<BaseResponseDTO<AirplaneResponseDTO>> response = airplaneController.createAirplane(addAirplaneDTO, bindingResult);

        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertNull(response.getBody().getData());
        assertEquals("Airline not found", response.getBody().getMessage());
        verify(airplaneService, times(1)).createAirplane(addAirplaneDTO);
    }

    // --- updateAirplane ---

    @Test
    void testUpdateAirplane_Success() {
        // Menguji skenario sukses update airplane
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(airplaneService.updateAirplane(any(UpdateAirplaneDTO.class))).thenReturn(airplaneResponseDTO_GA_XYZ);

        ResponseEntity<BaseResponseDTO<AirplaneResponseDTO>> response = airplaneController.updateAirplane(updateAirplaneDTO, bindingResult);

        assertNotNull(response);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("GA-XYZ", response.getBody().getData().getId());
        assertEquals("Airplane updated successfully", response.getBody().getMessage());
        verify(airplaneService, times(1)).updateAirplane(updateAirplaneDTO);
    }

    @Test
    void testUpdateAirplane_Fail_ValidationErrors() {
        // Menguji update gagal karena validasi DTO
        when(bindingResult.hasFieldErrors()).thenReturn(true);
        when(bindingResult.getFieldErrors()).thenReturn(List.of(new FieldError("updateAirplaneDTO", "model", "Model is required")));

        ResponseEntity<BaseResponseDTO<AirplaneResponseDTO>> response = airplaneController.updateAirplane(updateAirplaneDTO, bindingResult);

        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().getMessage().contains("Model is required"));
        verify(airplaneService, never()).updateAirplane(any());
    }

    @Test
    void testUpdateAirplane_Fail_ServiceReturnsNullId() {
        // Menguji update gagal karena service (misal: airplane not found)
        AirplaneResponseDTO failResponse = AirplaneResponseDTO.builder().id(null).message("Airplane not found").build();
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(airplaneService.updateAirplane(any(UpdateAirplaneDTO.class))).thenReturn(failResponse);

        ResponseEntity<BaseResponseDTO<AirplaneResponseDTO>> response = airplaneController.updateAirplane(updateAirplaneDTO, bindingResult);

        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertNull(response.getBody().getData());
        assertEquals("Airplane not found", response.getBody().getMessage());
        verify(airplaneService, times(1)).updateAirplane(updateAirplaneDTO);
    }

    // --- deleteAirplane ---

    @Test
    void testDeleteAirplane_Success() {
        // Menguji skenario sukses delete
        airplaneResponseDTO_GA_XYZ.setMessage("Airplane deleted successfully");
        when(airplaneService.deleteAirplane("GA-XYZ")).thenReturn(airplaneResponseDTO_GA_XYZ);

        ResponseEntity<BaseResponseDTO<AirplaneResponseDTO>> response = airplaneController.deleteAirplane("GA-XYZ");

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("GA-XYZ", response.getBody().getData().getId());
        assertEquals("Airplane deleted successfully", response.getBody().getMessage());
        verify(airplaneService, times(1)).deleteAirplane("GA-XYZ");
    }

    @Test
    void testDeleteAirplane_Fail_NotFound_NullId() {
        // Menguji delete gagal karena not found (service return null id)
        AirplaneResponseDTO failResponse = AirplaneResponseDTO.builder().id(null).message("Airplane not found").build();
        when(airplaneService.deleteAirplane("XX-XXX")).thenReturn(failResponse);

        ResponseEntity<BaseResponseDTO<AirplaneResponseDTO>> response = airplaneController.deleteAirplane("XX-XXX");

        assertNotNull(response);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Airplane not found", response.getBody().getMessage());
        verify(airplaneService, times(1)).deleteAirplane("XX-XXX");
    }

    @Test
    void testDeleteAirplane_Fail_NotFound_InactiveStatus() {
        // Menguji delete gagal karena not found (status already inactive)
        airplaneResponseDTO_SQ_ABC.setMessage("Airplane already inactive");
        when(airplaneService.deleteAirplane("SQ-ABC")).thenReturn(airplaneResponseDTO_SQ_ABC);

        ResponseEntity<BaseResponseDTO<AirplaneResponseDTO>> response = airplaneController.deleteAirplane("SQ-ABC");

        assertNotNull(response);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Airplane already inactive", response.getBody().getMessage());
        verify(airplaneService, times(1)).deleteAirplane("SQ-ABC");
    }

    @Test
    void testDeleteAirplane_Fail_BadRequest_InUse() {
        // Menguji delete gagal karena bad request (misal: airplane in use)
        airplaneResponseDTO_GA_XYZ.setMessage("Airplane is in use by flight F-123");
        when(airplaneService.deleteAirplane("GA-XYZ")).thenReturn(airplaneResponseDTO_GA_XYZ);

        ResponseEntity<BaseResponseDTO<AirplaneResponseDTO>> response = airplaneController.deleteAirplane("GA-XYZ");

        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Airplane is in use by flight F-123", response.getBody().getMessage());
        verify(airplaneService, times(1)).deleteAirplane("GA-XYZ");
    }

    @Test
    void testDeleteAirplane_Fail_InternalServerError() {
        // Menguji delete gagal karena exception
        String exceptionMessage = "Database connection error";
        when(airplaneService.deleteAirplane("GA-XYZ")).thenThrow(new RuntimeException(exceptionMessage));

        ResponseEntity<BaseResponseDTO<AirplaneResponseDTO>> response = airplaneController.deleteAirplane("GA-XYZ");

        assertNotNull(response);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Error in server: " + exceptionMessage, response.getBody().getMessage());
        verify(airplaneService, times(1)).deleteAirplane("GA-XYZ");
    }
}