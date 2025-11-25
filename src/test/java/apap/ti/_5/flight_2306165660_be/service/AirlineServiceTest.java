package apap.ti._5.flight_2306165660_be.service;

import apap.ti._5.flight_2306165660_be.dto.flight.request.airline.AddUpdateAirlineDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.response.AirlineResponseDTO;
import apap.ti._5.flight_2306165660_be.model.flight.Airline;
import apap.ti._5.flight_2306165660_be.model.flight.Flight;
import apap.ti._5.flight_2306165660_be.repository.flight.AirlineRepository;
import apap.ti._5.flight_2306165660_be.repository.flight.FlightRepository;
import apap.ti._5.flight_2306165660_be.service.flight.AirlineServiceImplementation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AirlineServiceTest {

    @Mock
    private AirlineRepository airlineRepository;

    @Mock
    private FlightRepository flightRepository;

    @InjectMocks
    private AirlineServiceImplementation airlineService;

    // Data-data umum untuk testing
    private Airline testAirline;
    private AddUpdateAirlineDTO addDTO;
    private String airlineId;

    @BeforeEach
    void setUp() {
        // Setup data mock
        airlineId = "GA";

        testAirline = new Airline();
        testAirline.setId(airlineId);
        testAirline.setName("Garuda Indonesia");
        testAirline.setCountry("Indonesia");
        testAirline.setCreatedAt(LocalDateTime.now());
        testAirline.setUpdatedAt(LocalDateTime.now());

        addDTO = AddUpdateAirlineDTO.builder()
                .id(airlineId)
                .name("Garuda Indonesia")
                .country("Indonesia")
                .build();
    }

    // ===========================================
    // Test untuk createAirline
    // ===========================================

    @Test
    @DisplayName("createAirline should return DTO when successful")
    void createAirline_Success() {
        // Menguji skenario sukses pembuatan airline
        when(airlineRepository.existsById(addDTO.getId())).thenReturn(false);
        ArgumentCaptor<Airline> airlineCaptor = ArgumentCaptor.forClass(Airline.class);
        when(airlineRepository.save(airlineCaptor.capture())).thenReturn(testAirline);

        AirlineResponseDTO response = airlineService.createAirline(addDTO);

        assertNotNull(response);
        assertEquals(airlineId, response.getId());
        assertEquals(addDTO.getName(), response.getName());
        
        verify(airlineRepository).existsById(addDTO.getId());
        verify(airlineRepository).save(any(Airline.class));
        assertEquals(addDTO.getId(), airlineCaptor.getValue().getId());
        assertEquals(addDTO.getName(), airlineCaptor.getValue().getName());
    }

    @Test
    @DisplayName("createAirline should return null if airline ID already exists")
    void createAirline_Failure_AlreadyExists() {
        // Menguji skenario gagal jika airline ID sudah ada
        
        when(airlineRepository.existsById(addDTO.getId())).thenReturn(true);

        AirlineResponseDTO response = airlineService.createAirline(addDTO);

        assertNull(response);
        verify(airlineRepository, never()).save(any());
    }

    // Test untuk getAllAirlines
    @Test
    @DisplayName("getAllAirlines should return list of DTOs")
    void getAllAirlines_Success() {
        // Menguji skenario sukses mengambil semua airline
        
        Airline airline2 = new Airline(); 
        airline2.setId("SQ"); 
        airline2.setName("Singapore Airlines");
        
        when(airlineRepository.findAll()).thenReturn(List.of(testAirline, airline2));

        List<AirlineResponseDTO> responses = airlineService.getAllAirlines();

        assertNotNull(responses);
        assertEquals(2, responses.size());
        assertEquals(airlineId, responses.get(0).getId());
        assertEquals("SQ", responses.get(1).getId());
    }

    @Test
    @DisplayName("getAllAirlines should return empty list if no airlines")
    void getAllAirlines_Success_Empty() {
        // Menguji skenario jika tidak ada data airline
        
        when(airlineRepository.findAll()).thenReturn(Collections.emptyList());

        List<AirlineResponseDTO> responses = airlineService.getAllAirlines();

        assertNotNull(responses);
        assertTrue(responses.isEmpty());
    }

    // Test untuk getActiveAirlines

    @Test
    @DisplayName("getActiveAirlines should return list of DTOs (based on findAll)")
    void getActiveAirlines_Success() {
        // Menguji implementasi getActiveAirlines
        
        Airline airline2 = new Airline(); 
        airline2.setId("SQ"); 
        airline2.setName("Singapore Airlines");
        
        when(airlineRepository.findAll()).thenReturn(List.of(testAirline, airline2));

        List<AirlineResponseDTO> responses = airlineService.getActiveAirlines();

        assertNotNull(responses);
        assertEquals(2, responses.size()); 
        assertEquals(airlineId, responses.get(0).getId());
        assertEquals("SQ", responses.get(1).getId());
        
        verify(airlineRepository).findAll();
    }

    @Test
    @DisplayName("getActiveAirlines should return empty list if findAll is empty")
    void getActiveAirlines_Success_Empty() {
        // Menguji getActiveAirlines jika findAll() mengembalikan kosong
        
        when(airlineRepository.findAll()).thenReturn(Collections.emptyList());

        List<AirlineResponseDTO> responses = airlineService.getActiveAirlines();

        assertNotNull(responses);
        assertTrue(responses.isEmpty());
    }

    // Test untuk getAirline (by ID)

    @Test
    @DisplayName("getAirline should return DTO if ID is found")
    void getAirline_Success_Found() {
        // Menguji skenario sukses mencari airline by ID
        
        when(airlineRepository.findById(airlineId)).thenReturn(Optional.of(testAirline));

        AirlineResponseDTO response = airlineService.getAirline(airlineId);

        assertNotNull(response);
        assertEquals(airlineId, response.getId());
    }

    @Test
    @DisplayName("getAirline should return null if ID is not found")
    void getAirline_Failure_NotFound() {
        // Menguji skenario jika airline by ID tidak ditemukan
        
        when(airlineRepository.findById("INVALID")).thenReturn(Optional.empty());

        AirlineResponseDTO response = airlineService.getAirline("INVALID");

        assertNull(response); // Method mengembalikan null jika tidak ditemukan
    }

    // Test untuk updateAirline

    @Test
    @DisplayName("updateAirline should return updated DTO when successful")
    void updateAirline_Success() {
        // Menguji skenario sukses update airline
        
        AddUpdateAirlineDTO updateDTO = AddUpdateAirlineDTO.builder()
                .id(airlineId)
                .name("New Airline Name")
                .country("New Country")
                .build();
        
        Airline updatedAirlineMock = new Airline();
        updatedAirlineMock.setId(updateDTO.getId());
        updatedAirlineMock.setName(updateDTO.getName());
        updatedAirlineMock.setCountry(updateDTO.getCountry());

        when(airlineRepository.findById(airlineId)).thenReturn(Optional.of(testAirline));
        
        ArgumentCaptor<Airline> airlineCaptor = ArgumentCaptor.forClass(Airline.class);
        when(airlineRepository.save(airlineCaptor.capture())).thenReturn(updatedAirlineMock);

        AirlineResponseDTO response = airlineService.updateAirline(updateDTO);

        assertNotNull(response);
        assertEquals(updateDTO.getName(), response.getName());
        assertEquals(updateDTO.getCountry(), response.getCountry());

        verify(airlineRepository).save(any(Airline.class));
        assertEquals(updateDTO.getName(), airlineCaptor.getValue().getName());
        assertEquals(updateDTO.getCountry(), airlineCaptor.getValue().getCountry());
    }

    @Test
    @DisplayName("updateAirline should return null if airline ID is not found")
    void updateAirline_Failure_NotFound() {
        // Menguji skenario gagal update jika airline tidak ditemukan
        
        AddUpdateAirlineDTO updateDTO = AddUpdateAirlineDTO.builder()
                .id("INVALID")
                .name("New Name")
                .build();
        
        when(airlineRepository.findById("INVALID")).thenReturn(Optional.empty());

        AirlineResponseDTO response = airlineService.updateAirline(updateDTO);

        assertNull(response);
        verify(airlineRepository, never()).save(any());
    }

    // Test untuk deleteAirline

    @Test
    @DisplayName("deleteAirline should delete airline and associated flights")
    void deleteAirline_Success() {
        // Menguji skenario sukses delete (termasuk delete flight terkait)
        
        Flight flight1 = new Flight();
        Flight flight2 = new Flight();
        List<Flight> flights = List.of(flight1, flight2);

        when(airlineRepository.findById(airlineId)).thenReturn(Optional.of(testAirline));
        when(flightRepository.findByAirline_Id(airlineId)).thenReturn(flights);

        AirlineResponseDTO response = airlineService.deleteAirline(airlineId);

        assertNotNull(response);
        assertEquals(airlineId, response.getId()); 
        verify(flightRepository).findByAirline_Id(airlineId);
        verify(flightRepository).deleteAll(flights);
        verify(airlineRepository).delete(testAirline);
    }

    @Test
    @DisplayName("deleteAirline should succeed even if no flights exist")
    void deleteAirline_Success_NoFlights() {
        // Menguji skenario delete sukses jika tidak ada flight terkait
        
        List<Flight> flights = Collections.emptyList();

        when(airlineRepository.findById(airlineId)).thenReturn(Optional.of(testAirline));
        when(flightRepository.findByAirline_Id(airlineId)).thenReturn(flights);

        AirlineResponseDTO response = airlineService.deleteAirline(airlineId);

        assertNotNull(response);
        assertEquals(airlineId, response.getId());

        verify(flightRepository).findByAirline_Id(airlineId);
        verify(flightRepository).deleteAll(flights);
        verify(airlineRepository).delete(testAirline);
    }

    @Test
    @DisplayName("deleteAirline should return null if airline ID is not found")
    void deleteAirline_Failure_NotFound() {
        // Menguji skenario gagal delete jika airline tidak ditemukan
        
        when(airlineRepository.findById("INVALID")).thenReturn(Optional.empty());

        AirlineResponseDTO response = airlineService.deleteAirline("INVALID");

        assertNull(response);
        verify(flightRepository, never()).findByAirline_Id(any());
        verify(flightRepository, never()).deleteAll(any());
        verify(airlineRepository, never()).delete(any());
    }
}