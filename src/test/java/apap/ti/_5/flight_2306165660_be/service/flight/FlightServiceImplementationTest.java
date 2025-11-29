package apap.ti._5.flight_2306165660_be.service.flight;

import apap.ti._5.flight_2306165660_be.dto.flight.helper.AirportDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.request.flight.AddFlightDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.request.flight.UpdateFlightDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.response.FlightResponseDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.response.FlightScheduleReminderDTO;
import apap.ti._5.flight_2306165660_be.model.flight.*;
import apap.ti._5.flight_2306165660_be.repository.flight.*;
import apap.ti._5.flight_2306165660_be.security.jwt.AuthPrincipal;
import apap.ti._5.flight_2306165660_be.security.jwt.JwtToAuthPrincipalConverter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FlightServiceImplementationTest {

    @Mock
    private FlightRepository flightRepository;
    @Mock
    private AirlineRepository airlineRepository;
    @Mock
    private AirplaneRepository airplaneRepository;
    @Mock
    private BookingRepository bookingRepository;
    @Mock
    private SeatRepository seatRepository;
    @Mock
    private ClassFlightService classFlightService;
    @Mock
    private JwtToAuthPrincipalConverter jwtToAuthPrincipalConverter;

    @InjectMocks
    private FlightServiceImplementation flightService;

    private Airline airline;
    private Airplane airplane;
    private Flight flight;
    private AddFlightDTO addFlightDTO;
    private UpdateFlightDTO updateFlightDTO;

    @BeforeEach
    void setUp() {
        airline = Airline.builder().id("GA").name("Garuda").build();
        airplane = Airplane.builder().id("GA-001").airline(airline).model("Boeing").seatCapacity(100).isDeleted(false).build();

        AirportDTO origin = new AirportDTO("CGK", "Soekarno Hatta", "Jakarta", "Indonesia");
        AirportDTO destination = new AirportDTO("DPS", "Ngurah Rai", "Bali", "Indonesia");

        flight = Flight.builder()
                .id("GA-001-001")
                .airline(airline)
                .airplane(airplane)
                .originAirport(origin)
                .destinationAirport(destination)
                .departureTime(LocalDateTime.now().plusDays(1))
                .arrivalTime(LocalDateTime.now().plusDays(1).plusHours(2))
                .status(1) // Scheduled
                .terminal("Terminal 3")
                .gate("Gate 1")
                .baggageAllowance(20)
                .facilities("WiFi")
                .classes(new ArrayList<>())
                .isDeleted(false)
                .build();

        addFlightDTO = AddFlightDTO.builder()
                .airlineId("GA")
                .airplaneId("GA-001")
                .originAirportCode("CGK").originAirportName("Jakarta").originAirportCity("Jakarta").originAirportCountry("ID")
                .destinationAirportCode("DPS").destinationAirportName("Bali").destinationAirportCity("Bali").destinationAirportCountry("ID")
                .departureTime(LocalDateTime.now().plusDays(2))
                .arrivalTime(LocalDateTime.now().plusDays(2).plusHours(2))
                .status(1)
                .terminal("Terminal 3")
                .gate("Gate 1")
                .baggageAllowance(20)
                .facilities("WiFi")
                .build();

        updateFlightDTO = UpdateFlightDTO.builder()
                .id("GA-001-001")
                .departureTime(LocalDateTime.now().plusDays(3))
                .arrivalTime(LocalDateTime.now().plusDays(3).plusHours(2))
                .terminal("Terminal 2")
                .gate("Gate 5")
                .baggageAllowance(25)
                .facilities("Meal")
                .build();
    }

    // ================== Create Flight Tests ==================

    @Test
    void testCreateFlight_Success_WithIdIncrementLogic() {
        when(airlineRepository.findById("GA")).thenReturn(Optional.of(airline));
        when(airplaneRepository.findById("GA-001")).thenReturn(Optional.of(airplane));
        when(flightRepository.findByDepartureTimeBetween(any(), any())).thenReturn(new ArrayList<>());
        
        Flight existingFlight = Flight.builder().id("GA-001-001").build();
        when(flightRepository.findByIdStartingWith("GA-001")).thenReturn(List.of(existingFlight));
        
        when(flightRepository.save(any(Flight.class))).thenAnswer(i -> i.getArgument(0));

        FlightResponseDTO result = flightService.createFlight(addFlightDTO);

        assertNotNull(result);
        assertEquals("GA-001-002", result.getFlightNumber());
        assertEquals("Scheduled", result.getStatus());
        verify(flightRepository, times(1)).save(any(Flight.class));
    }

    @Test
    void testCreateFlight_ValidationFailures() {
        // 1. Airline/Airplane null
        when(airlineRepository.findById("GA")).thenReturn(Optional.empty());
        assertTrue(flightService.createFlight(addFlightDTO).getMessage().contains("not found"));

        // 2. Airplane Deleted
        when(airlineRepository.findById("GA")).thenReturn(Optional.of(airline));
        when(airplaneRepository.findById("GA-001")).thenReturn(Optional.of(airplane.toBuilder().isDeleted(true).build()));
        assertTrue(flightService.createFlight(addFlightDTO).getMessage().contains("inactive/deleted"));
        
        when(airplaneRepository.findById("GA-001")).thenReturn(Optional.of(airplane));

        // 3. Time Invalid (Arrive before Depart)
        addFlightDTO.setArrivalTime(addFlightDTO.getDepartureTime().minusHours(1));
        assertTrue(flightService.createFlight(addFlightDTO).getMessage().contains("before arrival time"));

        // 4. Time Invalid (Depart in past)
        addFlightDTO.setArrivalTime(LocalDateTime.now().minusHours(1));
        addFlightDTO.setDepartureTime(LocalDateTime.now().minusHours(2));
        assertTrue(flightService.createFlight(addFlightDTO).getMessage().contains("in the future"));

        // 5. Airport Null
        addFlightDTO.setDepartureTime(LocalDateTime.now().plusDays(1));
        addFlightDTO.setArrivalTime(LocalDateTime.now().plusDays(1).plusHours(2));
        addFlightDTO.setOriginAirportCode(null);
        assertTrue(flightService.createFlight(addFlightDTO).getMessage().contains("code cannot be null"));

        // 6. Same Origin/Dest
        addFlightDTO.setOriginAirportCode("CGK");
        addFlightDTO.setDestinationAirportCode("CGK");
        assertTrue(flightService.createFlight(addFlightDTO).getMessage().contains("Origin must be different"));

        // 7. Airplane Conflict
        addFlightDTO.setDestinationAirportCode("DPS");
        when(flightRepository.findByDepartureTimeBetween(any(), any())).thenReturn(List.of(flight));
        assertTrue(flightService.createFlight(addFlightDTO).getMessage().contains("is used for flight"));
    }

    // ================== Get All Flights ==================

    @Test
    void testGetAllFlights_AllFilters() {
        Flight deletedFlight = flight.toBuilder().id("DEL").isDeleted(true).build();
        List<Flight> mockFlights = Arrays.asList(flight, deletedFlight);
        
        when(flightRepository.findAll()).thenReturn(mockFlights);
        
        List<FlightResponseDTO> result = flightService.getAllFlights("CGK", "DPS", "Garuda", "1", "false", "GA");
        assertEquals(1, result.size());

        result = flightService.getAllFlights(null, null, null, "invalid-status", null, null);
        assertNotNull(result);
        
        result = flightService.getAllFlights(null, null, null, null, "true", null);
        assertEquals(2, result.size());
    }

    // ================== Get Flight ==================

    @Test
    void testGetFlight_StatusTransitions() {
        LocalDateTime now = LocalDateTime.now();
        
        // 1. Scheduled -> In Flight
        flight.setStatus(1);
        flight.setDepartureTime(now.minusMinutes(10));
        flight.setArrivalTime(now.plusMinutes(50));
        when(flightRepository.findById("1")).thenReturn(Optional.of(flight));
        when(flightRepository.save(any())).thenReturn(flight);
        FlightResponseDTO res1 = flightService.getFlight("1");
        assertEquals("In Flight", res1.getStatus());

        // 2. Delayed -> In Flight
        flight.setStatus(4);
        when(flightRepository.findById("4")).thenReturn(Optional.of(flight));
        FlightResponseDTO res2 = flightService.getFlight("4");
        assertEquals("In Flight", res2.getStatus());

        // 3. In Flight -> Finished
        flight.setStatus(2);
        flight.setDepartureTime(now.minusHours(2));
        flight.setArrivalTime(now.minusHours(1));
        when(flightRepository.findById("2")).thenReturn(Optional.of(flight));
        FlightResponseDTO res3 = flightService.getFlight("2");
        assertEquals("Finished", res3.getStatus());
        
        // 4. Not Found
        when(flightRepository.findById("XXX")).thenReturn(Optional.empty());
        assertTrue(flightService.getFlight("XXX").getMessage().contains("not found"));
    }

    @Test
    void testConvertToDTO_AllStatuses() {
        flight.setStatus(3);
        when(flightRepository.findById("S3")).thenReturn(Optional.of(flight));
        assertEquals("Finished", flightService.getFlight("S3").getStatus());

        flight.setStatus(5);
        when(flightRepository.findById("S5")).thenReturn(Optional.of(flight));
        assertEquals("Cancelled", flightService.getFlight("S5").getStatus());
        
        flight.setStatus(99);
        when(flightRepository.findById("S99")).thenReturn(Optional.of(flight));
        assertEquals("Undefined", flightService.getFlight("S99").getStatus());
        
        flight.setStatus(1);
        flight.setDepartureTime(LocalDateTime.now().plusDays(1));
        when(flightRepository.findById("S1")).thenReturn(Optional.of(flight));
        assertEquals("Scheduled", flightService.getFlight("S1").getStatus());
    }

    // ================== Update Flight (Logic Coverage) ==================

    @Test
    void testUpdateFlight_LogicCheck() {
        when(flightRepository.findById(anyString())).thenReturn(Optional.of(flight));
        when(flightRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        LocalDateTime now = LocalDateTime.now();

        // 1. Update makes Scheduled -> Delayed
        flight.setStatus(1);
        flight.setDepartureTime(now.plusDays(1)); // Reset old time
        
        updateFlightDTO.setDepartureTime(now.plusDays(2)); // New time > Old time
        updateFlightDTO.setArrivalTime(now.plusDays(2).plusHours(2));
        
        FlightResponseDTO res1 = flightService.updateFlight(updateFlightDTO);
        assertNotNull(res1, "Response 1 should not be null");
        assertEquals("Delayed", res1.getStatus());

        // 2. Update makes Scheduled -> In Flight
        flight.setStatus(1);
        flight.setDepartureTime(now.plusDays(1)); // Reset
        
        updateFlightDTO.setDepartureTime(now.minusMinutes(10)); // Past
        updateFlightDTO.setArrivalTime(now.plusMinutes(50));    // Future
        
        FlightResponseDTO res2 = flightService.updateFlight(updateFlightDTO);
        assertNotNull(res2, "Response 2 should not be null");
        assertEquals("In Flight", res2.getStatus());
        
        // 3. Update makes In Flight -> Finished
        flight.setStatus(2);
        flight.setDepartureTime(now.minusHours(3)); // Reset
        
        updateFlightDTO.setDepartureTime(now.minusHours(3)); // Past
        updateFlightDTO.setArrivalTime(now.minusHours(1));   // Past
        
        FlightResponseDTO res3 = flightService.updateFlight(updateFlightDTO);
        assertNotNull(res3, "Response 3 should not be null");

        // 4. Update makes Scheduled -> Finished directly (Skip In Flight)
        flight.setStatus(1);
        flight.setDepartureTime(now.plusDays(1)); // Reset
        
        updateFlightDTO.setDepartureTime(now.minusHours(5)); // Past
        updateFlightDTO.setArrivalTime(now.minusHours(2));   // Past
        
        FlightResponseDTO res4 = flightService.updateFlight(updateFlightDTO);
        assertNotNull(res4, "Response 4 should not be null");
        assertEquals("Finished", res4.getStatus());
    }

    @Test
    void testUpdateFlight_Failures() {
        // 1. Flight Not Found
        when(flightRepository.findById("MISSING")).thenReturn(Optional.empty());
        assertTrue(flightService.updateFlight(updateFlightDTO.toBuilder().id("MISSING").build()).getMessage().contains("not found"));

        // 2. Flight Wrong Status
        flight.setStatus(3); // Finished
        when(flightRepository.findById(updateFlightDTO.getId())).thenReturn(Optional.of(flight));
        assertTrue(flightService.updateFlight(updateFlightDTO).getMessage().contains("not scheduled/delayed"));

        // 3. Flight Deleted
        flight.setStatus(1);
        flight.setDeleted(true);
        assertTrue(flightService.updateFlight(updateFlightDTO).getMessage().contains("deleted/cancelled"));
        
        // 4. Time Invalid (Arrive before Depart)
        flight.setDeleted(false);
        updateFlightDTO.setDepartureTime(LocalDateTime.now().plusHours(5));
        updateFlightDTO.setArrivalTime(LocalDateTime.now().plusHours(4)); // Invalid
        assertTrue(flightService.updateFlight(updateFlightDTO).getMessage().contains("must be before arrival"));
    }

    // ================== Delete Flight ==================

    @Test
    void testDeleteFlight_Success() {
        when(flightRepository.findById("ID")).thenReturn(Optional.of(flight));
        when(bookingRepository.findByFlight_Id("ID")).thenReturn(new ArrayList<>());
        when(seatRepository.findByClassFlight_Flight_Id("ID")).thenReturn(new ArrayList<>());
        when(flightRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        FlightResponseDTO res = flightService.deleteFlight("ID");
        assertEquals("Cancelled", res.getStatus());
        assertTrue(res.isInactive());
    }

    @Test
    void testDeleteFlight_Failures() {
        // 1. Not Found
        when(flightRepository.findById("MISSING")).thenReturn(Optional.empty());
        assertTrue(flightService.deleteFlight("MISSING").getMessage().contains("not found"));

        // 2. Wrong Status
        flight.setStatus(3);
        when(flightRepository.findById("ID")).thenReturn(Optional.of(flight));
        assertTrue(flightService.deleteFlight("ID").getMessage().contains("status is not scheduled/delayed"));

        // 3. Paid Booking Exists
        flight.setStatus(1);
        Booking paid = Booking.builder().status(1).build();
        when(bookingRepository.findByFlight_Id("ID")).thenReturn(List.of(paid));
        assertTrue(flightService.deleteFlight("ID").getMessage().contains("active booking"));

        // 4. Airplane Deleted
        when(bookingRepository.findByFlight_Id("ID")).thenReturn(new ArrayList<>());
        flight.getAirplane().setDeleted(true);
        assertTrue(flightService.deleteFlight("ID").getMessage().contains("Airplane associated"));
        flight.getAirplane().setDeleted(false); // reset
    }

    // ================== Reminder & Other ==================

    @Test
    void testGetActiveFlightTodayQty() {
        when(flightRepository.findByDepartureTimeBetweenAndIsDeletedAndStatusIn(any(), any(), eq(false), anyList()))
                .thenReturn(List.of(flight));
        assertEquals(1, flightService.getActiveFlightTodayQty());
    }

    @Test
    void testGetByAirplane() {
        when(flightRepository.findByAirplane_Id("GA-001")).thenReturn(List.of(flight));
        
        List<FlightResponseDTO> results = flightService.getByAirplane("GA-001");
        assertEquals(1, results.size());
        assertEquals("GA-001-001", results.get(0).getFlightNumber());
    }

    @Test
    void testGetFlightReminder() {
        AuthPrincipal user = AuthPrincipal.builder().email("me@test.com").build();
        when(jwtToAuthPrincipalConverter.getAuthenticatedPrincipal()).thenReturn(user);

        Flight f1 = flight.toBuilder().id("F1").build();
        Booking b1 = Booking.builder().email("me@test.com").status(1).build();
        
        when(flightRepository.findByDepartureTimeBetweenAndIsDeletedAndStatusIn(any(), any(), eq(false), anyList()))
                .thenReturn(List.of(f1));
        when(bookingRepository.findByFlight_Id("F1")).thenReturn(List.of(b1));
        
        // Test interval < 0 handling
        flightService.getFlightReminder(-1, UUID.randomUUID());
        
        // Test normal
        List<FlightScheduleReminderDTO> res = flightService.getFlightReminder(24, UUID.randomUUID());
        assertEquals(1, res.size());
        assertEquals("F1", res.get(0).getFlightNumber());
    }
}