package apap.ti._5.flight_2306165660_be.service.flight;

import apap.ti._5.flight_2306165660_be.dto.flight.request.airline.AddUpdateAirlineDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.response.AirlineResponseDTO;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AirlineServiceImplementationTest {

    @Mock
    private AirlineRepository airlineRepository;

    @Mock
    private FlightRepository flightRepository;

    @Mock
    private AirplaneRepository airplaneRepository;

    @InjectMocks
    private AirlineServiceImplementation airlineService;

    private Airline airline;
    private AddUpdateAirlineDTO addUpdateAirlineDTO;

    @BeforeEach
    void setUp() {
        airline = Airline.builder()
                .id("GA")
                .name("Garuda Indonesia")
                .country("Indonesia")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .isDeleted(false)
                .flights(new ArrayList<>())
                .airplanes(new ArrayList<>())
                .build();

        addUpdateAirlineDTO = AddUpdateAirlineDTO.builder()
                .id("GA")
                .name("Garuda Indonesia")
                .country("Indonesia")
                .build();
    }

    // ========================== CREATE AIRLINE TESTS ==========================

    @Test
    void testCreateAirline_Success() {
        when(airlineRepository.existsById(addUpdateAirlineDTO.getId())).thenReturn(false);
        when(airlineRepository.save(any(Airline.class))).thenReturn(airline);

        AirlineResponseDTO result = airlineService.createAirline(addUpdateAirlineDTO);

        assertNotNull(result);
        assertEquals(airline.getId(), result.getId());
        assertEquals(airline.getName(), result.getName());
        verify(airlineRepository, times(1)).save(any(Airline.class));
    }

    @Test
    void testCreateAirline_AlreadyExists_ReturnsNull() {
        when(airlineRepository.existsById(addUpdateAirlineDTO.getId())).thenReturn(true);

        AirlineResponseDTO result = airlineService.createAirline(addUpdateAirlineDTO);

        assertNull(result);
        verify(airlineRepository, never()).save(any(Airline.class));
    }

    // ========================== GET ALL AIRLINES TESTS ==========================

    @Test
    void testGetAllAirlines_Success() {
        when(airlineRepository.findAll()).thenReturn(List.of(airline));

        List<AirlineResponseDTO> result = airlineService.getAllAirlines();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(airline.getId(), result.get(0).getId());
    }

    // ========================== GET ACTIVE AIRLINES TESTS ==========================

    @Test
    void testGetActiveAirlines_Success() {
        when(airlineRepository.findByIsDeleted(false)).thenReturn(List.of(airline));

        List<AirlineResponseDTO> result = airlineService.getActiveAirlines();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(airline.getId(), result.get(0).getId());
    }

    // ========================== GET AIRLINE BY ID TESTS ==========================

    @Test
    void testGetAirline_Found() {
        when(airlineRepository.findById("GA")).thenReturn(Optional.of(airline));

        AirlineResponseDTO result = airlineService.getAirline("GA");

        assertNotNull(result);
        assertEquals("GA", result.getId());
    }

    @Test
    void testGetAirline_NotFound() {
        when(airlineRepository.findById("XX")).thenReturn(Optional.empty());

        AirlineResponseDTO result = airlineService.getAirline("XX");

        assertNull(result);
    }

    // ========================== UPDATE AIRLINE TESTS ==========================

    @Test
    void testUpdateAirline_Success() {
        when(airlineRepository.findById("GA")).thenReturn(Optional.of(airline));
        
        // Mocking save to return the updated object
        Airline updatedAirline = airline.toBuilder().name("Updated Name").build();
        when(airlineRepository.save(any(Airline.class))).thenReturn(updatedAirline);

        AddUpdateAirlineDTO updateDTO = AddUpdateAirlineDTO.builder()
                .id("GA")
                .name("Updated Name")
                .country("Indonesia")
                .build();

        AirlineResponseDTO result = airlineService.updateAirline(updateDTO);

        assertNotNull(result);
        assertEquals("Updated Name", result.getName());
        verify(airlineRepository, times(1)).save(any(Airline.class));
    }

    @Test
    void testUpdateAirline_NotFound_ReturnsNull() {
        when(airlineRepository.findById("GA")).thenReturn(Optional.empty());

        AirlineResponseDTO result = airlineService.updateAirline(addUpdateAirlineDTO);

        assertNull(result);
        verify(airlineRepository, never()).save(any(Airline.class));
    }

    // ========================== DELETE AIRLINE TESTS ==========================

    @Test
    void testDeleteAirline_Success_WithFlightsAndAirplanes() {
        // Setup mock data
        Flight flight = new Flight();
        flight.setId("FL-001");
        flight.setDeleted(false);
        flight.setStatus(1);

        Airplane airplane = new Airplane();
        airplane.setId("AP-001");
        airplane.setDeleted(false);

        airline.setFlights(List.of(flight));
        airline.setAirplanes(List.of(airplane));

        when(airlineRepository.findById("GA")).thenReturn(Optional.of(airline));
        when(airlineRepository.save(any(Airline.class))).thenReturn(airline);

        AirlineResponseDTO result = airlineService.deleteAirline("GA");

        assertNotNull(result);
        
        // Verify Airline is soft deleted
        assertTrue(airline.isDeleted());
        verify(airlineRepository, times(1)).save(airline);

        // Verify Flights are soft deleted and cancelled
        assertTrue(flight.isDeleted());
        assertEquals(5, flight.getStatus()); // Status 5 = Cancelled
        verify(flightRepository, times(1)).saveAll(anyList());

        // Verify Airplanes are soft deleted
        assertTrue(airplane.isDeleted());
        verify(airplaneRepository, times(1)).saveAll(anyList());
    }

    @Test
    void testDeleteAirline_Success_NoFlightsOrAirplanes() {
        airline.setFlights(new ArrayList<>());
        airline.setAirplanes(null); // Testing null handling

        when(airlineRepository.findById("GA")).thenReturn(Optional.of(airline));
        when(airlineRepository.save(any(Airline.class))).thenReturn(airline);

        AirlineResponseDTO result = airlineService.deleteAirline("GA");

        assertNotNull(result);
        assertTrue(airline.isDeleted());
        
        verify(airlineRepository, times(1)).save(airline);
        verify(flightRepository, never()).saveAll(anyList());
        verify(airplaneRepository, never()).saveAll(anyList());
    }

    @Test
    void testDeleteAirline_NotFound_ReturnsNull() {
        when(airlineRepository.findById("XX")).thenReturn(Optional.empty());

        AirlineResponseDTO result = airlineService.deleteAirline("XX");

        assertNull(result);
        verify(airlineRepository, never()).save(any(Airline.class));
    }
}