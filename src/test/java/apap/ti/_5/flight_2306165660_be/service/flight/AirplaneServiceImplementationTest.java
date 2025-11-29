package apap.ti._5.flight_2306165660_be.service.flight;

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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AirplaneServiceImplementationTest {

    @Mock
    private AirplaneRepository airplaneRepository;

    @Mock
    private AirlineRepository airlineRepository;

    @Mock
    private FlightRepository flightRepository;

    @InjectMocks
    private AirplaneServiceImplementation airplaneService;

    private Airline airline;
    private Airplane airplane;
    private AddAirplaneDTO addAirplaneDTO;
    private UpdateAirplaneDTO updateAirplaneDTO;

    @BeforeEach
    void setUp() {
        airline = Airline.builder()
                .id("GA")
                .name("Garuda Indonesia")
                .build();

        airplane = Airplane.builder()
                .id("GA-ABC")
                .airline(airline)
                .model("Boeing 737")
                .seatCapacity(180)
                .manufactureYear(2020)
                .isDeleted(false)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        addAirplaneDTO = AddAirplaneDTO.builder()
                .airlineId("GA")
                .model("Boeing 737")
                .seatCapacity(180)
                .manufactureYear(2020)
                .build();

        updateAirplaneDTO = UpdateAirplaneDTO.builder()
                .id("GA-ABC")
                .airlineId("GA")
                .model("Boeing 777")
                .seatCapacity(200)
                .manufactureYear(2021)
                .build();
    }

    // ================== createAirplane Tests ==================

    @Test
    void testCreateAirplane_Success() {
        when(airplaneRepository.existsById(anyString())).thenReturn(false);
        when(airlineRepository.findById("GA")).thenReturn(Optional.of(airline));
        when(airplaneRepository.save(any(Airplane.class))).thenAnswer(invocation -> invocation.getArgument(0));

        AirplaneResponseDTO result = airplaneService.createAirplane(addAirplaneDTO);

        assertNotNull(result);
        assertTrue(result.getId().startsWith("GA-"));
        assertEquals("Boeing 737", result.getModel());
        assertEquals("Active", result.getStatus());
        
        verify(airplaneRepository, times(1)).save(any(Airplane.class));
    }

    @Test
    void testCreateAirplane_AirlineNotFound() {
        when(airplaneRepository.existsById(anyString())).thenReturn(false);
        when(airlineRepository.findById("GA")).thenReturn(Optional.empty());

        AirplaneResponseDTO result = airplaneService.createAirplane(addAirplaneDTO);

        assertNull(result);
        verify(airplaneRepository, never()).save(any(Airplane.class));
    }

    // ================== reviveAirplane Tests ==================

    @Test
    void testReviveAirplane_Success() {
        airplane.setDeleted(true);
        when(airplaneRepository.findById("GA-ABC")).thenReturn(Optional.of(airplane));
        when(airplaneRepository.save(any(Airplane.class))).thenAnswer(invocation -> invocation.getArgument(0));

        AirplaneResponseDTO result = airplaneService.reviveAirplane("GA-ABC");

        assertNotNull(result);
        assertEquals("Active", result.getStatus());
        verify(airplaneRepository, times(1)).save(any(Airplane.class));
    }

    @Test
    void testReviveAirplane_NotFound() {
        when(airplaneRepository.findById("GA-ABC")).thenReturn(Optional.empty());

        AirplaneResponseDTO result = airplaneService.reviveAirplane("GA-ABC");

        assertNotNull(result);
        assertNull(result.getId());
        assertTrue(result.getMessage().contains("not found"));
        verify(airplaneRepository, never()).save(any(Airplane.class));
    }

    // ================== Read Tests ==================

    @Test
    void testGetAllAirplanes() {
        Airplane airplane2 = Airplane.builder().id("GA-XYZ").airline(airline).build();
        when(airplaneRepository.findAll()).thenReturn(Arrays.asList(airplane, airplane2));

        List<AirplaneResponseDTO> result = airplaneService.getAllAirplanes();

        assertEquals(2, result.size());
        assertEquals("GA-ABC", result.get(0).getId());
        assertEquals("GA-XYZ", result.get(1).getId());
    }

    @Test
    void testGetActiveAirplanes() {
        when(airplaneRepository.findByIsDeleted(false)).thenReturn(Arrays.asList(airplane));

        List<AirplaneResponseDTO> result = airplaneService.getActiveAirplanes();

        assertEquals(1, result.size());
        assertEquals("GA-ABC", result.get(0).getId());
    }

    @Test
    void testGetAirplane_Found() {
        when(airplaneRepository.findById("GA-ABC")).thenReturn(Optional.of(airplane));

        AirplaneResponseDTO result = airplaneService.getAirplane("GA-ABC");

        assertNotNull(result);
        assertEquals("GA-ABC", result.getId());
    }

    @Test
    void testGetAirplane_NotFound() {
        when(airplaneRepository.findById("GA-ABC")).thenReturn(Optional.empty());

        AirplaneResponseDTO result = airplaneService.getAirplane("GA-ABC");

        assertNull(result);
    }

    // ================== updateAirplane Tests ==================

    @Test
    void testUpdateAirplane_Success() {
        when(airplaneRepository.findById("GA-ABC")).thenReturn(Optional.of(airplane));
        when(airlineRepository.findById("GA")).thenReturn(Optional.of(airline));
        when(airplaneRepository.save(any(Airplane.class))).thenAnswer(invocation -> invocation.getArgument(0));

        AirplaneResponseDTO result = airplaneService.updateAirplane(updateAirplaneDTO);

        assertNotNull(result);
        assertEquals("Boeing 777", result.getModel());
    }

    @Test
    void testUpdateAirplane_AirplaneNotFound() {
        when(airplaneRepository.findById("GA-ABC")).thenReturn(Optional.empty());
        AirplaneResponseDTO result = airplaneService.updateAirplane(updateAirplaneDTO);
        assertNull(result);
    }

    @Test
    void testUpdateAirplane_AirlineNotFound() {
        when(airplaneRepository.findById("GA-ABC")).thenReturn(Optional.of(airplane));
        when(airlineRepository.findById("GA")).thenReturn(Optional.empty());
        AirplaneResponseDTO result = airplaneService.updateAirplane(updateAirplaneDTO);
        assertNull(result);
    }

    @Test
    void testUpdateAirplane_AirplaneIsDeleted() {
        airplane.setDeleted(true);
        when(airplaneRepository.findById("GA-ABC")).thenReturn(Optional.of(airplane));
        when(airlineRepository.findById("GA")).thenReturn(Optional.of(airline));
        AirplaneResponseDTO result = airplaneService.updateAirplane(updateAirplaneDTO);
        assertNull(result);
    }

    // ================== deleteAirplane Tests (Fixed) ==================

    @Test
    void testDeleteAirplane_NotFound() {
        // Fix: Removed unnecessary stubbing for flightRepository
        when(airplaneRepository.findById("GA-ABC")).thenReturn(Optional.empty());

        AirplaneResponseDTO result = airplaneService.deleteAirplane("GA-ABC");

        assertNotNull(result);
        assertTrue(result.getMessage().contains("does not exists/already deleted"));
        // Memastikan flightRepository tidak dipanggil
        verify(flightRepository, never()).findByAirplane_Id(anyString());
    }

    @Test
    void testDeleteAirplane_AlreadyDeleted() {
        // Fix: Removed unnecessary stubbing for flightRepository
        Airplane deletedAirplane = airplane.toBuilder().isDeleted(true).build();
        when(airplaneRepository.findById("GA-ABC")).thenReturn(Optional.of(deletedAirplane));
        
        AirplaneResponseDTO result = airplaneService.deleteAirplane("GA-ABC");

        assertNotNull(result);
        assertTrue(result.getMessage().contains("does not exists/already deleted"));
        // Memastikan flightRepository tidak dipanggil
        verify(flightRepository, never()).findByAirplane_Id(anyString());
    }

    @Test
    void testDeleteAirplane_InUse_Scheduled() {
        when(airplaneRepository.findById("GA-ABC")).thenReturn(Optional.of(airplane));
        
        Flight flight = Flight.builder()
                .id("F-001")
                .status(1) // Scheduled
                .originAirport(AirportDTO.builder().code("CGK").build())
                .destinationAirport(AirportDTO.builder().code("DPS").build())
                .build();
        
        // Disini kita perlu stub flightRepository karena airplane TIDAK null dan TIDAK deleted
        when(flightRepository.findByAirplane_Id("GA-ABC")).thenReturn(Arrays.asList(flight));

        AirplaneResponseDTO result = airplaneService.deleteAirplane("GA-ABC");

        assertNotNull(result);
        assertTrue(result.getMessage().contains("Failed to delete airplane"));
        assertTrue(result.getMessage().contains("Scheduled"));
        
        verify(airplaneRepository, never()).delete(any());
    }

    @Test
    void testDeleteAirplane_InUse_InFlight() {
        when(airplaneRepository.findById("GA-ABC")).thenReturn(Optional.of(airplane));
        
        Flight flight = Flight.builder()
                .id("F-002")
                .status(2) // In Flight
                .originAirport(AirportDTO.builder().code("CGK").build())
                .destinationAirport(AirportDTO.builder().code("DPS").build())
                .build();
        
        when(flightRepository.findByAirplane_Id("GA-ABC")).thenReturn(Arrays.asList(flight));

        AirplaneResponseDTO result = airplaneService.deleteAirplane("GA-ABC");

        assertTrue(result.getMessage().contains("In Flight"));
        verify(airplaneRepository, never()).delete(any());
    }

    @Test
    void testDeleteAirplane_Success() {
        when(airplaneRepository.findById("GA-ABC")).thenReturn(Optional.of(airplane));
        
        // Flight status 3 (Finished) - safe to delete
        Flight flight = Flight.builder()
                .id("F-003")
                .status(3) 
                .build();
        
        List<Flight> flights = Arrays.asList(flight);
        when(flightRepository.findByAirplane_Id("GA-ABC")).thenReturn(flights);

        AirplaneResponseDTO result = airplaneService.deleteAirplane("GA-ABC");

        assertNotNull(result);
        assertEquals("Airplane deleted successfully", result.getMessage());
        
        // Verify flights are soft deleted first
        verify(flightRepository, times(1)).save(argThat(f -> f.getStatus() == 5 && f.isDeleted()));
        
        // Verify hard delete calls
        verify(flightRepository, times(1)).deleteAll(flights);
        verify(airplaneRepository, times(1)).delete(airplane);
    }
}