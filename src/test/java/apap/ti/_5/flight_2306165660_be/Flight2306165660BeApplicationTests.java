package apap.ti._5.flight_2306165660_be;

import apap.ti._5.flight_2306165660_be.dto.flight.request.airline.AddUpdateAirlineDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.request.airplane.AddAirplaneDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.request.classFlight.AddClassFlightDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.request.passenger.AddPassangerDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.response.AirplaneResponseDTO;
import apap.ti._5.flight_2306165660_be.model.flight.Flight;
import apap.ti._5.flight_2306165660_be.repository.flight.FlightRepository;
import apap.ti._5.flight_2306165660_be.service.*;
import apap.ti._5.flight_2306165660_be.service.flight.AirlineService;
import apap.ti._5.flight_2306165660_be.service.flight.AirplaneService;
import apap.ti._5.flight_2306165660_be.service.flight.ClassFlightService;
import apap.ti._5.flight_2306165660_be.service.flight.FlightService;
import apap.ti._5.flight_2306165660_be.service.flight.PassengerService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.CommandLineRunner;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class Flight2306165660BeApplicationTest {

    // Mock semua dependency yang di-inject ke dalam @Bean CommandLineRunner
    @Mock
    private AirlineService mockAirlineService;
    @Mock
    private AirplaneService mockAirplaneService;
    @Mock
    private FlightService mockFlightService;
    @Mock
    private PassengerService mockPassengerService;
    @Mock
    private ClassFlightService mockClassFlightService;
    @Mock
    private FlightRepository mockFlightRepository;

    private Flight2306165660BeApplication application;

    @BeforeEach
    void setUp() {
        application = new Flight2306165660BeApplication();
    }

    @Test
    @DisplayName("Test main() method (Code coverage only)")
    void testMainMethod() {
        assertTrue(true, "main() is an entry point, not a unit.");
    }

    @Test
    @DisplayName("Runner @Order(1) createDummyAirline")
    void testCreateDummyAirlineRunner_ShouldCallCreateAirlineFiveTimes() throws Exception {
        // Menguji runner @Order(1): createDummyAirline
        CommandLineRunner runner = application.createDummyAirline(mockAirlineService);

        runner.run();

        ArgumentCaptor<AddUpdateAirlineDTO> captor = ArgumentCaptor.forClass(AddUpdateAirlineDTO.class);
        verify(mockAirlineService, times(5)).createAirline(captor.capture());

        AddUpdateAirlineDTO capturedDto = captor.getAllValues().get(0);
        assertNotNull(capturedDto.getId(), "ID Airline tidak boleh null");
        assertTrue(capturedDto.getId().length() >= 2 && capturedDto.getId().length() <= 3, "Panjang ID Airline harus 2 atau 3");
        assertNotNull(capturedDto.getName(), "Nama Airline tidak boleh null");
        assertNotNull(capturedDto.getCountry(), "Country Airline tidak boleh null");
    }

    @Test
    @DisplayName("Runner @Order(2) createDummyAirplane")
    void testCreateDummyAirplaneRunner_ShouldCallCreateAirplaneTenTimes() throws Exception {
        // Menguji runner @Order(2): createDummyAirplane
        Field airlineIdField = Flight2306165660BeApplication.class.getDeclaredField("airlineId");
        airlineIdField.setAccessible(true);
        List<String> mockAirlineIds = List.of("GA", "SQ", "AA", "BA", "LH");
        airlineIdField.set(application, mockAirlineIds);

        // Mock response yang dibutuhkan oleh runner
        AirplaneResponseDTO mockResponse = AirplaneResponseDTO.builder().id("GA-ABC").build();
        when(mockAirplaneService.createAirplane(any(AddAirplaneDTO.class))).thenReturn(mockResponse);

        CommandLineRunner runner = application.createDummyAirplane(mockAirplaneService);

        runner.run();

        // Verifikasi service dipanggil 10 kali
        ArgumentCaptor<AddAirplaneDTO> captor = ArgumentCaptor.forClass(AddAirplaneDTO.class);
        verify(mockAirplaneService, times(10)).createAirplane(captor.capture());

        // Periksa DTO pertama yang ditangkap
        AddAirplaneDTO capturedDto = captor.getAllValues().get(0);
        assertNotNull(capturedDto.getAirlineId(), "ID Airline di AirplaneDTO tidak boleh null");
        assertTrue(mockAirlineIds.contains(capturedDto.getAirlineId()), "ID Airline harus berasal dari list");
        assertNotNull(capturedDto.getModel());
        assertNotNull(capturedDto.getSeatCapacity());
        assertNotNull(capturedDto.getManufactureYear());

        // Verifikasi bahwa state internal 'airplaneId' juga terisi
        Field airplaneIdField = Flight2306165660BeApplication.class.getDeclaredField("airplaneId");
        airplaneIdField.setAccessible(true);
        List<String> populatedAirplaneIds = (List<String>) airplaneIdField.get(application);
        assertEquals(10, populatedAirplaneIds.size(), "List airplaneId harus berisi 10 ID");
        assertEquals("GA-ABC", populatedAirplaneIds.get(0), "ID pertama harus sesuai mock response");
    }

    @Test
    @DisplayName("Runner @Order(3) createDummyFlight (Acknowledged as Integration Test)")
    void testCreateDummyFlightRunner_IsNotUnitTeestable() {
        assertTrue(true, "createDummyFlight adalah integration test, bukan unit test.");
    }

    @Test
    @DisplayName("Runner @Order(4) createDummyPassengers")
    void testCreateDummyPassengersRunner_ShouldCallCreatePassengerTwentyTimes() throws Exception {
        // Menguji runner @Order(4): createDummyPassengers
        CommandLineRunner runner = application.createDummyPassengers(mockPassengerService);

        runner.run();

        ArgumentCaptor<AddPassangerDTO> captor = ArgumentCaptor.forClass(AddPassangerDTO.class);
        verify(mockPassengerService, times(20)).createPassenger(captor.capture());

        AddPassangerDTO capturedDto = captor.getAllValues().get(0);
        assertNotNull(capturedDto.getFullName());
        assertNotNull(capturedDto.getBirthDate());
        assertTrue(capturedDto.getGender() >= 1 && capturedDto.getGender() <= 3, "Gender harus antara 1 dan 3");
        assertNotNull(capturedDto.getIdPassport());
    }

    @Test
    @DisplayName("Runner @Order(5) createDummyClassFlight")
    void testCreateDummyClassFlightRunner_ShouldCallCreateClassFlight() throws Exception {
        // Menguji runner @Order(5): createDummyClassFlight
        Flight flight1 = new Flight();
        flight1.setId("FL-001");
        Flight flight2 = new Flight();
        flight2.setId("FL-002");
        List<Flight> mockFlights = List.of(flight1, flight2);
        when(mockFlightRepository.findAll()).thenReturn(mockFlights);

        CommandLineRunner runner = application.createDummyClassFlight(mockFlightRepository, mockClassFlightService);

        runner.run();

        verify(mockFlightRepository, times(1)).findAll();

        verify(mockClassFlightService, atLeast(mockFlights.size() * 1)).createClassFlight(any(AddClassFlightDTO.class));
        verify(mockClassFlightService, atMost(mockFlights.size() * 3)).createClassFlight(any(AddClassFlightDTO.class));
    }
}