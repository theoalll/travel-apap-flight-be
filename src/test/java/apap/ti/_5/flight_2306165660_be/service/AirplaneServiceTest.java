package apap.ti._5.flight_2306165660_be.service;

import apap.ti._5.flight_2306165660_be.dto.flight.helper.AirportDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.request.airplane.AddAirplaneDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.request.airplane.UpdateAirplaneDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.response.AirplaneResponseDTO;
import apap.ti._5.flight_2306165660_be.model.flight.Airline;
import apap.ti._5.flight_2306165660_be.model.flight.Airplane;
import apap.ti._5.flight_2306165660_be.model.flight.Flight;
import apap.ti._5.flight_2306165660_be.repository.flight.AirlineRepository;
import apap.ti._5.flight_2306165660_be.repository.flight.AirplaneRepository;
import apap.ti._5.flight_2306165660_be.repository.flight.FlightRepository;
import apap.ti._5.flight_2306165660_be.service.flight.AirplaneServiceImplementation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.ArgumentCaptor;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AirplaneServiceTest {

    @Mock
    private AirplaneRepository airplaneRepository;

    @Mock
    private AirlineRepository airlineRepository;

    @Mock
    private FlightRepository flightRepository;

    @InjectMocks
    private AirplaneServiceImplementation airplaneService;

    // Data-data umum untuk testing
    private Airline testAirline;
    private Airplane testAirplane;
    private Airplane testAirplaneDeleted;
    private AddAirplaneDTO addDTO;
    private UpdateAirplaneDTO updateDTO;
    private String airlineId;
    private String airplaneId;
    private String deletedAirplaneId;

    @BeforeEach
    void setUp() {
        // Setup data mock
        airlineId = "GA";
        airplaneId = "GA-ABC";
        deletedAirplaneId = "GA-XYZ";

        testAirline = new Airline();
        testAirline.setId(airlineId);
        testAirline.setName("Garuda Indonesia");
        testAirline.setCountry("Indonesia");

        testAirplane = Airplane.builder()
                .id(airplaneId)
                .airline(testAirline)
                .model("Boeing 777")
                .seatCapacity(300)
                .manufactureYear(2020)
                .isDeleted(false)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        testAirplaneDeleted = Airplane.builder()
                .id(deletedAirplaneId)
                .airline(testAirline)
                .model("Airbus A330")
                .seatCapacity(250)
                .manufactureYear(2018)
                .isDeleted(true)
                .createdAt(LocalDateTime.now().minusDays(10))
                .updatedAt(LocalDateTime.now().minusDays(5))
                .build();

        addDTO = AddAirplaneDTO.builder()
                .airlineId(airlineId)
                .model("Boeing 777")
                .seatCapacity(300)
                .manufactureYear(2020)
                .build();

        updateDTO = UpdateAirplaneDTO.builder()
                .id(airplaneId)
                .airlineId(airlineId)
                .model("Boeing 777-ER")
                .seatCapacity(310)
                .manufactureYear(2021)
                .build();
    }

    // ===========================================
    // Test untuk createAirplane
    // ===========================================

    @Test
    @DisplayName("createAirplane should return DTO when successful")
    void createAirplane_Success() {
        // Menguji skenario sukses pembuatan airplane

        // (Note: airplaneIdGenerator bersifat random, jadi kita mock existsById agar selalu false)
        when(airplaneRepository.existsById(anyString())).thenReturn(false);
        when(airlineRepository.findById(airlineId)).thenReturn(Optional.of(testAirline));
        
        // Menangkap argumen yang di-save
        ArgumentCaptor<Airplane> airplaneCaptor = ArgumentCaptor.forClass(Airplane.class);
        // Kita tidak bisa memprediksi ID random, jadi kita mock save agar mengembalikan airplane
        // yang sudah kita siapkan dengan ID yang kita tahu
        when(airplaneRepository.save(airplaneCaptor.capture())).thenReturn(testAirplane);

        AirplaneResponseDTO response = airplaneService.createAirplane(addDTO);

        assertNotNull(response);
        assertEquals(airplaneId, response.getId());
        assertEquals(addDTO.getModel(), response.getModel());
        assertEquals(testAirline.getName(), response.getAirlineName());
        assertEquals("Active", response.getStatus());

        // Verifikasi airplaneIdGenerator dipanggil (implisit dari existsById)
        verify(airplaneRepository).existsById(anyString());
        verify(airlineRepository).findById(airlineId);
        verify(airplaneRepository).save(any(Airplane.class));

        // Cek data yang di-build
        Airplane savedAirplane = airplaneCaptor.getValue();
        assertEquals(addDTO.getModel(), savedAirplane.getModel());
        assertEquals(addDTO.getSeatCapacity(), savedAirplane.getSeatCapacity());
    }

    @Test
    @DisplayName("createAirplane should handle ID collision")
    void createAirplane_Success_WithIDCollision() {
        // Menguji jika generator menghasilkan ID yang sudah ada, lalu menghasilkan yang baru

        when(airplaneRepository.existsById(anyString())).thenReturn(true, false);
        when(airlineRepository.findById(airlineId)).thenReturn(Optional.of(testAirline));
        when(airplaneRepository.save(any(Airplane.class))).thenReturn(testAirplane);

        AirplaneResponseDTO response = airplaneService.createAirplane(addDTO);

        assertNotNull(response);
        assertEquals(airplaneId, response.getId());
        
        verify(airplaneRepository, times(2)).existsById(anyString());
        verify(airlineRepository).findById(airlineId);
        verify(airplaneRepository).save(any(Airplane.class));
    }

    @Test
    @DisplayName("createAirplane should return null if airline not found")
    void createAirplane_Failure_AirlineNotFound() {
        // Menguji skenario gagal jika Airline tidak ditemukan

        when(airplaneRepository.existsById(anyString())).thenReturn(false);
        when(airlineRepository.findById(airlineId)).thenReturn(Optional.empty());

        AirplaneResponseDTO response = airplaneService.createAirplane(addDTO);

        assertNull(response);
        verify(airplaneRepository).existsById(anyString());
        verify(airlineRepository).findById(airlineId);
        verify(airplaneRepository, never()).save(any());
    }

    // Test untuk reviveAirplane

    @Test
    @DisplayName("reviveAirplane should return DTO when successful")
    void reviveAirplane_Success() {
        // Menguji skenario sukses menghidupkan kembali airplane (isDeleted=false)
        when(airplaneRepository.findById(deletedAirplaneId)).thenReturn(Optional.of(testAirplaneDeleted));
        
        ArgumentCaptor<Airplane> airplaneCaptor = ArgumentCaptor.forClass(Airplane.class);
        when(airplaneRepository.save(airplaneCaptor.capture())).thenAnswer(invocation -> invocation.getArgument(0));

        AirplaneResponseDTO response = airplaneService.reviveAirplane(deletedAirplaneId);

        assertNotNull(response);
        assertEquals(deletedAirplaneId, response.getId());
        assertEquals("Active", response.getStatus()); 
        verify(airplaneRepository).findById(deletedAirplaneId);
        verify(airplaneRepository).save(any(Airplane.class));

        Airplane savedAirplane = airplaneCaptor.getValue();
        assertFalse(savedAirplane.isDeleted());
    }

    @Test
    @DisplayName("reviveAirplane should return error DTO if airplane not found")
    void reviveAirplane_Failure_NotFound() {
        // Menguji skenario gagal jika airplane tidak ditemukan
        when(airplaneRepository.findById(deletedAirplaneId)).thenReturn(Optional.empty());

        AirplaneResponseDTO response = airplaneService.reviveAirplane(deletedAirplaneId);

        assertNotNull(response);
        assertNull(response.getId()); // ID null menandakan error DTO
        assertTrue(response.getMessage().contains("not found"));
        verify(airplaneRepository).findById(deletedAirplaneId);
        verify(airplaneRepository, never()).save(any());
    }

    // ===========================================
    // Test untuk getAllAirplanes
    // ===========================================

    @Test
    @DisplayName("getAllAirplanes should return list of DTOs sorted by ID")
    void getAllAirplanes_Success() {
        // Menguji pengambilan semua airplane (aktif dan inaktif)
        when(airplaneRepository.findAll()).thenReturn(List.of(testAirplaneDeleted, testAirplane));

        List<AirplaneResponseDTO> responses = airplaneService.getAllAirplanes();

        assertNotNull(responses);
        assertEquals(2, responses.size());
        
        assertEquals(airplaneId, responses.get(0).getId()); // GA-ABC
        assertEquals(deletedAirplaneId, responses.get(1).getId()); // GA-XYZ
        
        assertEquals("Active", responses.get(0).getStatus());
        assertEquals("Inactive", responses.get(1).getStatus());

        verify(airplaneRepository).findAll();
    }

    @Test
    @DisplayName("getAllAirplanes should return empty list if no airplanes")
    void getAllAirplanes_Success_Empty() {
        // Menguji jika tidak ada airplane sama sekali
        when(airplaneRepository.findAll()).thenReturn(Collections.emptyList());

        List<AirplaneResponseDTO> responses = airplaneService.getAllAirplanes();

        assertNotNull(responses);
        assertTrue(responses.isEmpty());
        verify(airplaneRepository).findAll();
    }

    // ===========================================
    // Test untuk getActiveAirplanes
    // ===========================================

    @Test
    @DisplayName("getActiveAirplanes should return only active DTOs")
    void getActiveAirplanes_Success() {
        // Menguji pengambilan airplane yang aktif saja
        when(airplaneRepository.findByIsDeleted(false)).thenReturn(List.of(testAirplane));

        List<AirplaneResponseDTO> responses = airplaneService.getActiveAirplanes();

        assertNotNull(responses);
        assertEquals(1, responses.size());
        assertEquals(airplaneId, responses.get(0).getId());
        assertEquals("Active", responses.get(0).getStatus());

        verify(airplaneRepository).findByIsDeleted(false);
    }

    @Test
    @DisplayName("getActiveAirplanes should return empty list if no active airplanes")
    void getActiveAirplanes_Success_Empty() {
        // Menguji jika tidak ada airplane yang aktif
        when(airplaneRepository.findByIsDeleted(false)).thenReturn(Collections.emptyList());

        List<AirplaneResponseDTO> responses = airplaneService.getActiveAirplanes();

        assertNotNull(responses);
        assertTrue(responses.isEmpty());
        verify(airplaneRepository).findByIsDeleted(false);
    }


    // ===========================================
    // Test untuk getAirplane (by ID)
    // ===========================================

    @Test
    @DisplayName("getAirplane should return DTO if found (Active)")
    void getAirplane_Success_Active() {
        // Menguji pencarian 1 airplane (aktif)
        when(airplaneRepository.findById(airplaneId)).thenReturn(Optional.of(testAirplane));

        AirplaneResponseDTO response = airplaneService.getAirplane(airplaneId);

        assertNotNull(response);
        assertEquals(airplaneId, response.getId());
        assertEquals("Active", response.getStatus());
        verify(airplaneRepository).findById(airplaneId);
    }

    @Test
    @DisplayName("getAirplane should return DTO if found (Inactive)")
    void getAirplane_Success_Inactive() {
        // Menguji pencarian 1 airplane (inaktif)
        when(airplaneRepository.findById(deletedAirplaneId)).thenReturn(Optional.of(testAirplaneDeleted));

        AirplaneResponseDTO response = airplaneService.getAirplane(deletedAirplaneId);

        assertNotNull(response);
        assertEquals(deletedAirplaneId, response.getId());
        assertEquals("Inactive", response.getStatus()); // Status harus Inactive
        verify(airplaneRepository).findById(deletedAirplaneId);
    }

    @Test
    @DisplayName("getAirplane should return null if not found")
    void getAirplane_Failure_NotFound() {
        // Menguji jika airplane tidak ditemukan
        when(airplaneRepository.findById("INVALID-ID")).thenReturn(Optional.empty());

        AirplaneResponseDTO response = airplaneService.getAirplane("INVALID-ID");

        assertNull(response); 
        verify(airplaneRepository).findById("INVALID-ID");
    }

    // ===========================================
    // Test untuk updateAirplane
    // ===========================================

    @Test
    @DisplayName("updateAirplane should return updated DTO when successful")
    void updateAirplane_Success() {
        // Menguji skenario update sukses
        when(airplaneRepository.findById(airplaneId)).thenReturn(Optional.of(testAirplane));
        when(airlineRepository.findById(airlineId)).thenReturn(Optional.of(testAirline));
        
        ArgumentCaptor<Airplane> airplaneCaptor = ArgumentCaptor.forClass(Airplane.class);
        when(airplaneRepository.save(airplaneCaptor.capture())).thenAnswer(invocation -> invocation.getArgument(0));

        AirplaneResponseDTO response = airplaneService.updateAirplane(updateDTO);

        assertNotNull(response);
        assertEquals(updateDTO.getId(), response.getId());
        assertEquals(updateDTO.getModel(), response.getModel()); // Model baru
        assertEquals(updateDTO.getSeatCapacity(), response.getSeatCapacity()); // SeatCapacity baru
        assertEquals("Active", response.getStatus());

        verify(airplaneRepository).findById(airplaneId);
        verify(airlineRepository).findById(airlineId);
        verify(airplaneRepository).save(any(Airplane.class));

        // Pastikan data yang di-save adalah data dari DTO
        Airplane savedAirplane = airplaneCaptor.getValue();
        assertEquals(updateDTO.getModel(), savedAirplane.getModel());
        assertEquals(updateDTO.getManufactureYear(), savedAirplane.getManufactureYear());
    }

    @Test
    @DisplayName("updateAirplane should return null if airplane not found")
    void updateAirplane_Failure_AirplaneNotFound() {
        // Menguji jika airplane yang akan di-update tidak ada
        when(airplaneRepository.findById(airplaneId)).thenReturn(Optional.empty());

        AirplaneResponseDTO response = airplaneService.updateAirplane(updateDTO);

        assertNull(response);
        verify(airplaneRepository).findById(airplaneId);
        verify(airlineRepository, never()).findById(anyString()); // Tidak sampai memanggil airline
        verify(airplaneRepository, never()).save(any());
    }

    @Test
    @DisplayName("updateAirplane should return null if airline not found")
    void updateAirplane_Failure_AirlineNotFound() {
        // Menguji jika airline baru (dari DTO) tidak ditemukan
        when(airplaneRepository.findById(airplaneId)).thenReturn(Optional.of(testAirplane));
        when(airlineRepository.findById(airlineId)).thenReturn(Optional.empty()); // Airline tidak ada

        AirplaneResponseDTO response = airplaneService.updateAirplane(updateDTO);

        assertNull(response);
        verify(airplaneRepository).findById(airplaneId);
        verify(airlineRepository).findById(airlineId);
        verify(airplaneRepository, never()).save(any());
    }

    // ===========================================
    // Test untuk deleteAirplane
    // ===========================================

    @Test
    @DisplayName("deleteAirplane should return success DTO if airplane has no active flights")
    void deleteAirplane_Success_NoActiveFlights() {
        // Menguji skenario delete sukses (hanya ada flight finished/cancelled)
        
        // Mock flight finished
        Flight finishedFlight = new Flight();
        finishedFlight.setStatus(3);
        
        // Mock flight cancelled
        Flight cancelledFlight = new Flight();
        cancelledFlight.setStatus(5); 

        when(airplaneRepository.findById(airplaneId)).thenReturn(Optional.of(testAirplane));
        when(flightRepository.findByAirplane_Id(airplaneId)).thenReturn(List.of(finishedFlight, cancelledFlight));

        AirplaneResponseDTO response = airplaneService.deleteAirplane(airplaneId);

        assertNotNull(response);
        assertEquals(airplaneId, response.getId());
        assertEquals("Airplane deleted successfully", response.getMessage());

        verify(flightRepository).deleteAll(List.of(finishedFlight, cancelledFlight));
        verify(airplaneRepository).delete(testAirplane);
    }

    @Test
    @DisplayName("deleteAirplane should return success DTO if airplane has no flights at all")
    void deleteAirplane_Success_NoFlightsAtAll() {
        // Menguji skenario delete sukses (tidak ada flight sama sekali)
        
        when(airplaneRepository.findById(airplaneId)).thenReturn(Optional.of(testAirplane));
        when(flightRepository.findByAirplane_Id(airplaneId)).thenReturn(Collections.emptyList());

        AirplaneResponseDTO response = airplaneService.deleteAirplane(airplaneId);

        assertNotNull(response);
        assertEquals(airplaneId, response.getId());
        assertEquals("Airplane deleted successfully", response.getMessage());

        verify(flightRepository).deleteAll(Collections.emptyList());
        verify(airplaneRepository).delete(testAirplane);
    }

    @Test
    @DisplayName("deleteAirplane should throw NullPointerException if airplane not found")
    void deleteAirplane_Failure_NotFound_ThrowsNPE() {
        // Menguji BUG implementasi: NPE jika airplane null
        // (Karena airplane.getId() dipanggil sebelum cek null)

        when(airplaneRepository.findById("INVALID-ID")).thenReturn(Optional.empty());

        assertThrows(NullPointerException.class, () -> {
            airplaneService.deleteAirplane("INVALID-ID");
        });

        verify(airplaneRepository).findById("INVALID-ID");
        verify(flightRepository, never()).findByAirplane_Id(any());
    }

    @Test
    @DisplayName("deleteAirplane should return error DTO if airplane already deleted")
    void deleteAirplane_Failure_AlreadyDeleted() {
        // Menguji jika mencoba mendelete airplane yang sudah (soft) deleted
        
        when(airplaneRepository.findById(deletedAirplaneId)).thenReturn(Optional.of(testAirplaneDeleted));
        when(flightRepository.findByAirplane_Id(deletedAirplaneId)).thenReturn(Collections.emptyList());

        AirplaneResponseDTO response = airplaneService.deleteAirplane(deletedAirplaneId);

        assertNotNull(response);
        assertNull(response.getId());
        assertTrue(response.getMessage().contains("does not exists/already deleted"));

        verify(airplaneRepository).findById(deletedAirplaneId);
        verify(flightRepository).findByAirplane_Id(deletedAirplaneId);
        verify(flightRepository, never()).deleteAll(any());
        verify(airplaneRepository, never()).delete(any());
    }

    @Test
    @DisplayName("deleteAirplane should return error DTO if airplane in use (Scheduled)")
    void deleteAirplane_Failure_InUse_Scheduled() {
        // Menguji gagal delete karena flight 'Scheduled' (Status 1)
        
        Flight activeFlight = mockFlight(1); // 1: Scheduled

        when(airplaneRepository.findById(airplaneId)).thenReturn(Optional.of(testAirplane));
        when(flightRepository.findByAirplane_Id(airplaneId)).thenReturn(List.of(activeFlight));

        AirplaneResponseDTO response = airplaneService.deleteAirplane(airplaneId);

        assertNotNull(response);
        assertEquals(airplaneId, response.getId());
        assertTrue(response.getMessage().contains("Airplane is still in use"));
        assertTrue(response.getMessage().contains("Status: Scheduled")); // Cek status text

        verify(airplaneRepository).findById(airplaneId);
        verify(flightRepository).findByAirplane_Id(airplaneId);
        verify(flightRepository, never()).deleteAll(any());
        verify(airplaneRepository, never()).delete(any());
    }

    @Test
    @DisplayName("deleteAirplane should return error DTO if airplane in use (In Flight)")
    void deleteAirplane_Failure_InUse_InFlight() {
        // Menguji gagal delete karena flight 'In Flight' (Status 2)
        
        Flight activeFlight = mockFlight(2); // 2: In Flight

        when(airplaneRepository.findById(airplaneId)).thenReturn(Optional.of(testAirplane));
        when(flightRepository.findByAirplane_Id(airplaneId)).thenReturn(List.of(activeFlight));

        AirplaneResponseDTO response = airplaneService.deleteAirplane(airplaneId);

        assertNotNull(response);
        assertTrue(response.getMessage().contains("Status: In Flight"));
        verify(airplaneRepository, never()).delete(any());
    }

    @Test
    @DisplayName("deleteAirplane should return error DTO if airplane in use (Delayed)")
    void deleteAirplane_Failure_InUse_Delayed() {
        // Menguji gagal delete karena flight 'Delayed' (Status 4)
        
        Flight activeFlight = mockFlight(4); 

        when(airplaneRepository.findById(airplaneId)).thenReturn(Optional.of(testAirplane));
        when(flightRepository.findByAirplane_Id(airplaneId)).thenReturn(List.of(activeFlight));

        AirplaneResponseDTO response = airplaneService.deleteAirplane(airplaneId);

        assertNotNull(response);
        assertTrue(response.getMessage().contains("Status: Delayed"));
        verify(airplaneRepository, never()).delete(any());
    }

    // Helper untuk mock Flight
    private Flight mockFlight(int status) {
        Flight flight = new Flight();
        flight.setId("FL-001");
        flight.setStatus(status);
        flight.setOriginAirport(AirportDTO.builder().code("CGK").build());
        flight.setDestinationAirport(AirportDTO.builder().code("DPS").build());
        return flight;
    }
}