package apap.ti._5.flight_2306165660_be.service.flight;

import apap.ti._5.flight_2306165660_be.dto.flight.external.response.CustomerResponseDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.helper.AirportDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.helper.BookingChartResponseDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.helper.PassengerSeatDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.request.booking.AddBookingDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.request.booking.UpdateBookingDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.response.BookingResponseDTO;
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
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingServiceImplementationTest {

    @Mock private BookingRepository bookingRepository;
    @Mock private FlightRepository flightRepository;
    @Mock private ClassFlightRepository classFlightRepository;
    @Mock private PassengerRepository passengerRepository;
    @Mock private SeatRepository seatRepository;
    @Mock private BookingPassengerRepository bookingPassengerRepository;
    @Mock private PassengerService passengerService;
    @Mock private ExternalApiService externalApiService;
    @Mock private JwtToAuthPrincipalConverter jwtToAuthPrincipalConverter;

    @InjectMocks
    private BookingServiceImplementation bookingService;

    private Airline airline;
    private Flight flight;
    private ClassFlight classFlight;
    private Passenger passenger;
    private Seat seat;
    private Booking booking;
    private BookingPassenger bookingPassenger;
    private AddBookingDTO addBookingDTO;
    private UpdateBookingDTO updateBookingDTO;
    private CustomerResponseDTO customerResponseDTO;
    private UUID passengerId;

    @BeforeEach
    void setUp() {
        passengerId = UUID.randomUUID();

        // 1. Setup Airline
        airline = Airline.builder()
                .id("GA")
                .name("Garuda Indonesia")
                .build();

        // 2. Setup Flight
        flight = Flight.builder()
                .id("GA-CGK-DPS-001")
                .airline(airline)
                .status(1) // Scheduled
                .departureTime(LocalDateTime.now().plusDays(1))
                .arrivalTime(LocalDateTime.now().plusDays(1).plusHours(2))
                .originAirport(new AirportDTO("CGK", "Jakarta", "Jakarta", "Indonesia"))
                .destinationAirport(new AirportDTO("DPS", "Bali", "Denpasar", "Indonesia"))
                .isDeleted(false)
                .build();

        // 3. Setup ClassFlight
        classFlight = ClassFlight.builder()
                .id(1)
                .classType("Economy")
                .price(1000000)
                .availableSeats(50)
                .flight(flight)
                .build();

        // 4. Setup Seat (PENTING: Harus link ke ClassFlight yang sama untuk logic filter)
        seat = Seat.builder()
                .id(100)
                .seatCode("EC001")
                .isBooked(true) // Asumsi awal sudah booked untuk skenario update/delete
                .classFlight(classFlight)
                .build();

        // 5. Setup Passenger (PENTING: List Seat harus diisi agar loop cleanup jalan)
        List<Seat> passengerSeats = new ArrayList<>();
        passengerSeats.add(seat);
        
        passenger = Passenger.builder()
                .id(passengerId)
                .fullName("John Doe")
                .seatList(passengerSeats)
                .build();
        
        // Link balik seat ke passenger
        seat.setPassenger(passenger);

        // 6. Setup Booking
        booking = Booking.builder()
                .id("BOOK-001")
                .flight(flight)
                .classFlight(classFlight)
                .email("john@example.com")
                .phone("08123456789")
                .passengerCount(1)
                .status(1) // Unpaid
                .totalPrice(1000000)
                .isDeleted(false)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        // 7. Setup BookingPassenger (Penghubung Booking <-> Passenger)
        bookingPassenger = BookingPassenger.builder()
                .id(UUID.randomUUID())
                .booking(booking)
                .passenger(passenger)
                .build();

        // 8. DTOs
        PassengerSeatDTO passengerSeatDTO = new PassengerSeatDTO(passengerId, 100);
        List<PassengerSeatDTO> passengerSeatList = new ArrayList<>();
        passengerSeatList.add(passengerSeatDTO);

        addBookingDTO = AddBookingDTO.builder()
                .contactEmail("john@example.com")
                .contactPhone("08123456789")
                .flightId("GA-CGK-DPS-001")
                .classFlightId(1)
                .passengerCount(1)
                .passangerSeatList(passengerSeatList)
                .build();

        updateBookingDTO = UpdateBookingDTO.builder()
                .id("BOOK-001")
                .contactEmail("jane@example.com")
                .contactPhone("08987654321")
                .classFlightId(1)
                .passengerCount(1)
                .passangerSeatList(passengerSeatList)
                .build();

        customerResponseDTO = new CustomerResponseDTO();
        customerResponseDTO.setId(UUID.randomUUID());
        customerResponseDTO.setEmail("john@example.com");
    }

    // ==========================================
    // 1. UPDATE BOOKING COVERAGE
    // ==========================================

    @Test
    void testUpdateBooking_Success_WithSeatCleanup() {
        // Mock data existing
        when(bookingRepository.findById(anyString())).thenReturn(Optional.of(booking));
        when(classFlightRepository.findById(anyInt())).thenReturn(Optional.of(classFlight));
        when(passengerRepository.existsById(any(UUID.class))).thenReturn(true);
        
        // Mock BookingPassenger retrieval (ini yang memicu loop cleanup kursi lama)
        when(bookingPassengerRepository.findByBooking_Id(anyString())).thenReturn(List.of(bookingPassenger));
        
        // Mock Seat & Passenger lookup untuk loop penambahan kursi baru
        Seat newSeat = Seat.builder().id(200).seatCode("EC002").isBooked(false).classFlight(classFlight).build();
        // Gunakan DTO update dengan kursi yang berbeda untuk memaksa cleanup & add new
        updateBookingDTO.getPassangerSeatList().get(0).setSeatId(200); 
        
        when(seatRepository.findById(200)).thenReturn(Optional.of(newSeat));
        when(passengerRepository.findById(any(UUID.class))).thenReturn(Optional.of(passenger));
        when(bookingRepository.save(any(Booking.class))).thenReturn(booking);

        BookingResponseDTO response = bookingService.updateBooking(updateBookingDTO);

        assertTrue(response.getMessage().contains("Successfully updated booking"));
        // Verifikasi kursi lama dihapus (cleanup logic tereksekusi)
        verify(seatRepository, times(1)).save(seat); // seat lama (id 100) disave (unbooked)
        verify(seatRepository, times(1)).save(newSeat); // seat baru (id 200) disave (booked)
    }

    @Test
    void testUpdateBooking_BookingNotFound() {
        when(bookingRepository.findById("BOOK-001")).thenReturn(Optional.empty());
        BookingResponseDTO response = bookingService.updateBooking(updateBookingDTO);
        assertTrue(response.getMessage().contains("not found"));
    }

    @Test
    void testUpdateBooking_BookingStatusInvalid() {
        booking.setStatus(3); // Cancelled
        when(bookingRepository.findById("BOOK-001")).thenReturn(Optional.of(booking));
        BookingResponseDTO response = bookingService.updateBooking(updateBookingDTO);
        assertTrue(response.getMessage().contains("cancelled/rescheduled"));
    }

    @Test
    void testUpdateBooking_FlightStatusInvalid() {
        flight.setStatus(2); // In Flight
        when(bookingRepository.findById("BOOK-001")).thenReturn(Optional.of(booking));
        BookingResponseDTO response = bookingService.updateBooking(updateBookingDTO);
        assertTrue(response.getMessage().contains("in flight/finished"));
    }

    @Test
    void testUpdateBooking_ClassFlightNotFound() {
        when(bookingRepository.findById("BOOK-001")).thenReturn(Optional.of(booking));
        when(classFlightRepository.findById(anyInt())).thenReturn(Optional.empty());
        BookingResponseDTO response = bookingService.updateBooking(updateBookingDTO);
        assertTrue(response.getMessage().contains("Flight class with id"));
    }

    @Test
    void testUpdateBooking_PassengerCountInvalid_Zero() {
        when(bookingRepository.findById("BOOK-001")).thenReturn(Optional.of(booking));
        when(classFlightRepository.findById(anyInt())).thenReturn(Optional.of(classFlight));
        updateBookingDTO.setPassangerSeatList(new ArrayList<>()); // Empty list
        BookingResponseDTO response = bookingService.updateBooking(updateBookingDTO);
        assertTrue(response.getMessage().contains("minimum 1 passenger"));
    }

    @Test
    void testUpdateBooking_PassengerCountInvalid_TooMany() {
        when(bookingRepository.findById("BOOK-001")).thenReturn(Optional.of(booking));
        when(classFlightRepository.findById(anyInt())).thenReturn(Optional.of(classFlight));
        List<PassengerSeatDTO> many = new ArrayList<>();
        for(int i=0; i<11; i++) many.add(new PassengerSeatDTO(UUID.randomUUID(), i));
        updateBookingDTO.setPassangerSeatList(many);
        BookingResponseDTO response = bookingService.updateBooking(updateBookingDTO);
        assertTrue(response.getMessage().contains("Maximum 10 passengers"));
    }

    @Test
    void testUpdateBooking_NotEnoughSeats() {
        when(bookingRepository.findById("BOOK-001")).thenReturn(Optional.of(booking));
        when(classFlightRepository.findById(anyInt())).thenReturn(Optional.of(classFlight));
        classFlight.setAvailableSeats(0);
        // Current booked is 1, but we request 1. Logic check: available < requested?
        // Wait, logic is: if (classFlight.getAvailableSeats() < booking.getPassengerCount())
        // Let's force fail:
        booking.setPassengerCount(5); 
        BookingResponseDTO response = bookingService.updateBooking(updateBookingDTO);
        assertTrue(response.getMessage().contains("Not enough seats"));
    }

    @Test
    void testUpdateBooking_PassengerNotExist() {
        when(bookingRepository.findById("BOOK-001")).thenReturn(Optional.of(booking));
        when(classFlightRepository.findById(anyInt())).thenReturn(Optional.of(classFlight));
        when(passengerRepository.existsById(any(UUID.class))).thenReturn(false);
        BookingResponseDTO response = bookingService.updateBooking(updateBookingDTO);
        assertTrue(response.getMessage().contains("not found"));
    }

    @Test
    void testUpdateBooking_NewSeatNotFound() {
        when(bookingRepository.findById("BOOK-001")).thenReturn(Optional.of(booking));
        when(classFlightRepository.findById(anyInt())).thenReturn(Optional.of(classFlight));
        when(passengerRepository.existsById(any(UUID.class))).thenReturn(true);
        when(bookingPassengerRepository.findByBooking_Id(anyString())).thenReturn(List.of(bookingPassenger));
        when(seatRepository.findById(anyInt())).thenReturn(Optional.empty()); // Seat null
        
        BookingResponseDTO response = bookingService.updateBooking(updateBookingDTO);
        assertTrue(response.getMessage().contains("Seat with id"));
    }

    @Test
    void testUpdateBooking_NewSeatAlreadyBooked() {
        when(bookingRepository.findById("BOOK-001")).thenReturn(Optional.of(booking));
        when(classFlightRepository.findById(anyInt())).thenReturn(Optional.of(classFlight));
        when(passengerRepository.existsById(any(UUID.class))).thenReturn(true);
        when(bookingPassengerRepository.findByBooking_Id(anyString())).thenReturn(List.of(bookingPassenger));
        
        Seat bookedSeat = Seat.builder().id(200).isBooked(true).seatCode("XX").build();
        updateBookingDTO.getPassangerSeatList().get(0).setSeatId(200);
        when(seatRepository.findById(200)).thenReturn(Optional.of(bookedSeat));
        when(passengerRepository.findById(any())).thenReturn(Optional.of(passenger));

        BookingResponseDTO response = bookingService.updateBooking(updateBookingDTO);
        assertTrue(response.getMessage().contains("already booked"));
    }

    // ==========================================
    // 2. DELETE BOOKING COVERAGE
    // ==========================================

    @Test
    void testDeleteBooking_Success_WithSeatCleanup() {
        when(bookingRepository.findById("BOOK-001")).thenReturn(Optional.of(booking));
        
        // Penting: Mock agar loop cleanup kursi tereksekusi
        // Booking punya BookingPassenger -> Passenger -> SeatList -> Seat -> ClassFlight
        // Seat.ClassFlight.ID harus == Booking.ClassFlight.ID
        when(bookingPassengerRepository.findByBooking_Id("BOOK-001")).thenReturn(List.of(bookingPassenger));
        
        when(bookingRepository.save(any(Booking.class))).thenReturn(booking);

        BookingResponseDTO response = bookingService.deleteBooking("BOOK-001");

        assertTrue(response.getMessage().contains("Successfully cancel booking"));
        // Verify seat was unbooked
        verify(seatRepository, times(1)).save(seat); 
        assertFalse(seat.isBooked());
        assertNull(seat.getPassenger());
        verify(passengerRepository, times(1)).save(passenger);
    }

    @Test
    void testDeleteBooking_NotFound() {
        when(bookingRepository.findById("BOOK-999")).thenReturn(Optional.empty());
        BookingResponseDTO response = bookingService.deleteBooking("BOOK-999");
        assertTrue(response.getMessage().contains("not found"));
    }

    @Test
    void testDeleteBooking_AlreadyPaidOrCancelled() {
        booking.setStatus(2); // Paid
        when(bookingRepository.findById("BOOK-001")).thenReturn(Optional.of(booking));
        BookingResponseDTO response = bookingService.deleteBooking("BOOK-001");
        assertTrue(response.getMessage().contains("already paid or cancelled"));
    }

    @Test
    void testDeleteBooking_FlightInAir() {
        flight.setStatus(2); // In Flight
        when(bookingRepository.findById("BOOK-001")).thenReturn(Optional.of(booking));
        BookingResponseDTO response = bookingService.deleteBooking("BOOK-001");
        assertTrue(response.getMessage().contains("already in air"));
    }

    @Test
    void testDeleteBooking_Exception() {
        when(bookingRepository.findById(anyString())).thenThrow(new RuntimeException("DB Error"));
        BookingResponseDTO response = bookingService.deleteBooking("BOOK-001");
        assertTrue(response.getMessage().contains("Server error"));
    }

    // ==========================================
    // 3. CHART & STATISTICS
    // ==========================================

    @Test
    void testGetBookingChartData_Success_WithNullRevenue() {
        // Test case where Sum(revenue) returns null from DB
        List<Object[]> stats = new ArrayList<>();
        Object[] row = {flight, 5L, null}; // Revenue null
        stats.add(row);

        when(bookingRepository.findBookingStatisticsPerFlight(any(), any())).thenReturn(stats);

        BookingChartResponseDTO chart = bookingService.getBookingChartData(1, 2024);

        assertNotNull(chart);
        assertEquals(5L, chart.getSummaryTotalBookings());
        assertEquals(0.0, chart.getSummaryTotalRevenue()); // Should default to 0.0
        assertNotNull(chart.getTopPerformer());
    }

    @Test
    void testGetBookingChartData_EmptyList() {
        when(bookingRepository.findBookingStatisticsPerFlight(any(), any())).thenReturn(new ArrayList<>());

        BookingChartResponseDTO chart = bookingService.getBookingChartData(1, 2024);

        assertNotNull(chart);
        assertEquals(0, chart.getFlights().size());
        assertEquals("No Data", chart.getTopPerformer());
    }

    // ==========================================
    // 4. PAYMENT CALLBACK & CREATE
    // ==========================================

    @Test
    void testPaymentCallback_Success() {
        when(bookingRepository.findById("BOOK-001")).thenReturn(Optional.of(booking));
        when(bookingRepository.save(any(Booking.class))).thenReturn(booking);
        BookingResponseDTO response = bookingService.paymentCallback("BOOK-001");
        assertEquals("Payment callback processed successfully.", response.getMessage());
    }

    @Test
    void testPaymentCallback_NotFound() {
        when(bookingRepository.findById("BOOK-999")).thenReturn(Optional.empty());
        BookingResponseDTO response = bookingService.paymentCallback("BOOK-999");
        assertTrue(response.getMessage().contains("not found"));
    }

    @Test
    void testCreateBooking_SeatLookupReturnsNull() {
        // Case in CreateBooking where Seat ID is valid in DTO but not found in DB
        when(externalApiService.getCustomerByEmail(anyString())).thenReturn(customerResponseDTO);
        when(flightRepository.findById(anyString())).thenReturn(Optional.of(flight));
        when(classFlightRepository.findById(anyInt())).thenReturn(Optional.of(classFlight));
        when(passengerRepository.findById(any(UUID.class))).thenReturn(Optional.of(passenger));
        // Mock seat null
        when(seatRepository.findById(anyInt())).thenReturn(Optional.empty());

        BookingResponseDTO response = bookingService.createBooking(addBookingDTO);
        assertTrue(response.getMessage().contains("Seat selected is not found"));
    }

    // ==========================================
    // 5. GETTERS
    // ==========================================

    @Test
    void testGetAllBooking_Admin() {
        AuthPrincipal admin = AuthPrincipal.builder().role("SUPERADMIN").build();
        when(jwtToAuthPrincipalConverter.getAuthenticatedPrincipal()).thenReturn(admin);
        when(bookingRepository.findAll()).thenReturn(List.of(booking));
        
        List<BookingResponseDTO> res = bookingService.getAllBooking();
        assertEquals(1, res.size());
    }

    @Test
    void testGetAllBooking_Customer() {
        AuthPrincipal cust = AuthPrincipal.builder().role("CUSTOMER").email("john@example.com").build();
        when(jwtToAuthPrincipalConverter.getAuthenticatedPrincipal()).thenReturn(cust);
        when(bookingRepository.findByEmail("john@example.com")).thenReturn(List.of(booking));
        
        List<BookingResponseDTO> res = bookingService.getAllBooking();
        assertEquals(1, res.size());
    }

    @Test
    void testGetBooking_Success() {
        when(bookingRepository.findById("BOOK-001")).thenReturn(Optional.of(booking));
        BookingResponseDTO res = bookingService.getBooking("BOOK-001");
        assertEquals("BOOK-001", res.getId());
    }

    @Test
    void testGetBooking_NotFound() {
        when(bookingRepository.findById("BOOK-999")).thenReturn(Optional.empty());
        BookingResponseDTO res = bookingService.getBooking("BOOK-999");
        assertTrue(res.getMessage().contains("not found"));
    }

    @Test
    void testGetBookingCreatedTodayQty() {
        when(bookingRepository.countByCreatedAtBetween(any(), any())).thenReturn(5);
        int qty = bookingService.getBookingCreatedTodayQty();
        assertEquals(5, qty);
    }
    
    @Test
    void testConvertToBookingResponseDTO_Null() {
        when(bookingRepository.findById("NULL-ID")).thenReturn(Optional.empty());
        BookingResponseDTO dto = bookingService.getBooking("NULL-ID");
        assertNotNull(dto);
        assertTrue(dto.getMessage().contains("not found"));
    }
}