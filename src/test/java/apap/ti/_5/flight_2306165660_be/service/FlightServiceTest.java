package apap.ti._5.flight_2306165660_be.service;

import apap.ti._5.flight_2306165660_be.dto.flight.helper.AirportDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.request.flight.AddFlightDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.request.flight.UpdateFlightDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.response.FlightResponseDTO;
import apap.ti._5.flight_2306165660_be.model.*;
import apap.ti._5.flight_2306165660_be.model.flight.Airline;
import apap.ti._5.flight_2306165660_be.model.flight.Airplane;
import apap.ti._5.flight_2306165660_be.model.flight.Booking;
import apap.ti._5.flight_2306165660_be.model.flight.Flight;
import apap.ti._5.flight_2306165660_be.model.flight.Passenger;
import apap.ti._5.flight_2306165660_be.model.flight.Seat;
import apap.ti._5.flight_2306165660_be.repository.*;
import apap.ti._5.flight_2306165660_be.repository.flight.AirlineRepository;
import apap.ti._5.flight_2306165660_be.repository.flight.AirplaneRepository;
import apap.ti._5.flight_2306165660_be.repository.flight.BookingRepository;
import apap.ti._5.flight_2306165660_be.repository.flight.FlightRepository;
import apap.ti._5.flight_2306165660_be.repository.flight.SeatRepository;
import apap.ti._5.flight_2306165660_be.service.flight.ClassFlightService;
import apap.ti._5.flight_2306165660_be.service.flight.FlightServiceImplementation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class FlightServiceTest {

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


    @InjectMocks
    private FlightServiceImplementation flightService;

    // Data-data umum untuk testing
    private Airline testAirline;
    private Airplane testAirplane;
    private Airplane deletedAirplane;
    private Flight testFlight;
    private AddFlightDTO addDTO;
    private UpdateFlightDTO updateDTO;
    private AirportDTO originAirport;
    private AirportDTO destinationAirport;
    private LocalDateTime departureTime;
    private LocalDateTime arrivalTime;
    private String airlineId = "GA";
    private String airplaneId = "GA-ABC";
    private String flightId = "GA-ABC-001";

    @BeforeEach
    void setUp() {
        // Setup data mock
        departureTime = LocalDateTime.now().plusDays(5);
        arrivalTime = LocalDateTime.now().plusDays(5).plusHours(3);

        testAirline = new Airline();
        testAirline.setId(airlineId);
        testAirline.setName("Garuda Indonesia");

        testAirplane = Airplane.builder()
                .id(airplaneId)
                .airline(testAirline)
                .model("B737") // <-- PERBAIKAN 1: Menambahkan model untuk menghindari NPE
                .isDeleted(false)
                .build();
        
        deletedAirplane = Airplane.builder()
                .id("GA-XYZ")
                .airline(testAirline)
                .model("A320") // <-- (Perbaikan konsistensi)
                .isDeleted(true)
                .build();

        originAirport = AirportDTO.builder().code("CGK").name("Soekarno-Hatta").build();
        destinationAirport = AirportDTO.builder().code("DPS").name("Ngurah Rai").build();

        testFlight = Flight.builder()
                .id(flightId)
                .airline(testAirline)
                .airplane(testAirplane)
                .originAirport(originAirport)
                .destinationAirport(destinationAirport)
                .departureTime(departureTime)
                .arrivalTime(arrivalTime)
                .terminal("A1")
                .gate("Gate 1")
                .baggageAllowance(10)
                .facilities("WiFi")
                .status(1) // Scheduled
                .isDeleted(false)
                .classes(new ArrayList<>())
                .build();

        addDTO = AddFlightDTO.builder()
                .airlineId(airlineId)
                .airplaneId(airplaneId)
                .originAirportCode("CGK")
                .destinationAirportCode("DPS")
                .originAirportCountry("Indonesia")
                .originAirportCity("Jakarta")
                .originAirportName("Soekarno Hatta")
                .destinationAirportCountry("Indonesia")
                .destinationAirportCity("Bali")
                .destinationAirportName("Denpasar")
                .terminal("A1")
                .gate("Gate 1")
                .baggageAllowance(10)
                .facilities("Free meal")
                .departureTime(departureTime)
                .arrivalTime(arrivalTime)
                .status(1)
                .build();
        
        updateDTO = UpdateFlightDTO.builder()
                .id(flightId)
                .departureTime(departureTime.plusHours(1))
                .arrivalTime(arrivalTime.plusHours(1))
                .terminal("T3")
                .gate("G5")
                .baggageAllowance(25)
                .facilities("WiFi")
                .build();
    }

    // ===========================================
    // Test untuk createFlight
    // ===========================================

    @Test
    @DisplayName("createFlight should return DTO when successful (no existing flights)")
    void createFlight_Success_NoExistingFlights() {
        // Menguji skenario sukses (nomor flight jadi ...-001)
        when(airlineRepository.findById(airlineId)).thenReturn(Optional.of(testAirline));
        when(airplaneRepository.findById(airplaneId)).thenReturn(Optional.of(testAirplane));
        when(flightRepository.findByDepartureTimeBetween(departureTime, arrivalTime)).thenReturn(Collections.emptyList());
        when(flightRepository.findByIdStartingWith(airplaneId)).thenReturn(Collections.emptyList());
        
        ArgumentCaptor<Flight> flightCaptor = ArgumentCaptor.forClass(Flight.class);
        // Memastikan mock save() mengembalikan objek yang di-pass padanya
        when(flightRepository.save(flightCaptor.capture())).thenAnswer(invocation -> invocation.getArgument(0));

        FlightResponseDTO response = flightService.createFlight(addDTO);

        assertNotNull(response);
        assertEquals(airplaneId + "-001", response.getFlightNumber()); // ID harus 001
        assertEquals("Scheduled", response.getStatus()); // Status dikonversi
        
        verify(flightRepository).save(any(Flight.class));
        Flight savedFlight = flightCaptor.getValue();
        assertEquals(airplaneId + "-001", savedFlight.getId());
        assertEquals(addDTO.getAirlineId(), savedFlight.getAirline().getId());
    }

    @Test
    @DisplayName("createFlight should return DTO when successful (increment flight number)")
    void createFlight_Success_IncrementFlightNumber() {
        // Menguji skenario sukses (nomor flight jadi ...-002)
        // Flight.builder().id().build() tidak cukup karena implementasi baru mem-filter
        Flight existingFlight = Flight.builder().id("GA-ABC-001").build(); 

        when(airlineRepository.findById(airlineId)).thenReturn(Optional.of(testAirline));
        when(airplaneRepository.findById(airplaneId)).thenReturn(Optional.of(testAirplane));
        when(flightRepository.findByDepartureTimeBetween(departureTime, arrivalTime)).thenReturn(Collections.emptyList());
        when(flightRepository.findByIdStartingWith(airplaneId)).thenReturn(List.of(existingFlight));
        
        ArgumentCaptor<Flight> flightCaptor = ArgumentCaptor.forClass(Flight.class);
        when(flightRepository.save(flightCaptor.capture())).thenAnswer(invocation -> invocation.getArgument(0));

        FlightResponseDTO response = flightService.createFlight(addDTO);

        assertNotNull(response);
        assertEquals(airplaneId + "-002", response.getFlightNumber()); // ID harus 002
        
        verify(flightRepository).save(any(Flight.class));
        Flight savedFlight = flightCaptor.getValue();
        assertEquals(airplaneId + "-002", savedFlight.getId());
    }

    @Test
    @DisplayName("createFlight should return error DTO if airline or airplane not found")
    void createFlight_Failure_AirlineOrAirplaneNotFound() {
        // Menguji skenario gagal jika airline tidak ditemukan
        when(airlineRepository.findById(airlineId)).thenReturn(Optional.empty());
        when(airplaneRepository.findById(airplaneId)).thenReturn(Optional.of(testAirplane)); // Airplane ditemukan

        FlightResponseDTO response = flightService.createFlight(addDTO);

        assertNotNull(response);
        assertNull(response.getFlightNumber());
        assertTrue(response.getMessage().contains("Airplane associated with this flight is not found"));
        verify(flightRepository, never()).save(any());

        // Menguji skenario gagal jika airplane tidak ditemukan
        when(airlineRepository.findById(airlineId)).thenReturn(Optional.of(testAirline));
        when(airplaneRepository.findById(airplaneId)).thenReturn(Optional.empty()); // Airplane TİDAK ditemukan

        response = flightService.createFlight(addDTO);
        
        assertNotNull(response);
        assertNull(response.getFlightNumber());
        assertTrue(response.getMessage().contains("Airplane associated with this flight is not found"));
        verify(flightRepository, never()).save(any());
    }

    @Test
    @DisplayName("createFlight should return error DTO if airplane is inactive")
    void createFlight_Failure_AirplaneInactive() {
        // Menguji skenario gagal jika airplane inactive (isDeleted = true)
        when(airlineRepository.findById(airlineId)).thenReturn(Optional.of(testAirline));
        when(airplaneRepository.findById(airplaneId)).thenReturn(Optional.of(deletedAirplane)); // Airplane inaktif

        FlightResponseDTO response = flightService.createFlight(addDTO);

        assertNotNull(response);
        assertNull(response.getFlightNumber());
        assertTrue(response.getMessage().contains("is inactive/deleted"));
        verify(flightRepository, never()).save(any());
    }

    @Test
    @DisplayName("createFlight should return error DTO if arrival is before departure")
    void createFlight_Failure_InvalidTime() {
        // Menguji skenario gagal jika waktu tidak valid
        addDTO.setArrivalTime(departureTime.minusHours(1)); // Arrival SEBELUM departure

        when(airlineRepository.findById(airlineId)).thenReturn(Optional.of(testAirline));
        when(airplaneRepository.findById(airplaneId)).thenReturn(Optional.of(testAirplane));

        FlightResponseDTO response = flightService.createFlight(addDTO);

        assertNotNull(response);
        assertNull(response.getFlightNumber());
        assertTrue(response.getMessage().contains("Departure time must be before arrival time"));
        verify(flightRepository, never()).save(any());
    }

    @Test
    @DisplayName("createFlight should return error DTO if origin equals destination")
    void createFlight_Failure_SameAirport() {
        // Menguji skenario gagal jika bandara sama
        addDTO.setDestinationAirportCode("CGK"); // Sama dengan origin "CGK"

        when(airlineRepository.findById(airlineId)).thenReturn(Optional.of(testAirline));
        when(airplaneRepository.findById(airplaneId)).thenReturn(Optional.of(testAirplane));

        FlightResponseDTO response = flightService.createFlight(addDTO);

        assertNotNull(response);
        assertNull(response.getFlightNumber());
        assertTrue(response.getMessage().contains("Origin must be different than destination airport"));
        verify(flightRepository, never()).save(any());
    }

    @Test
    @DisplayName("createFlight should return error DTO if airplane is in use")
    void createFlight_Failure_AirplaneInUse() {
        // Menguji skenario gagal jika airplane sudah dipakai di jam itu
        
        // Mock flight lain yang menggunakan airplane yang sama
        Flight conflictingFlight = Flight.builder()
                                    .id("GA-ABC-999")
                                    .airplane(testAirplane) // Airplane SAMA
                                    .build();

        when(airlineRepository.findById(airlineId)).thenReturn(Optional.of(testAirline));
        when(airplaneRepository.findById(airplaneId)).thenReturn(Optional.of(testAirplane));
        // Mock ada flight di rentang waktu itu
        when(flightRepository.findByDepartureTimeBetween(departureTime, arrivalTime)).thenReturn(List.of(conflictingFlight));

        FlightResponseDTO response = flightService.createFlight(addDTO);

        assertNotNull(response);
        assertNull(response.getFlightNumber());
        assertTrue(response.getMessage().contains("is used for flight"));
        verify(flightRepository, never()).save(any());
    }

    // ===========================================
    // Test untuk getAllFlights
    // ===========================================

    @Test
    @DisplayName("getAllFlights should filter and sort flights")
    void getAllFlights_FiltersAndSorts() {
        // Menguji filter dan sorting
        
        Airline lionAir = new Airline();
        lionAir.setId("JT");
        lionAir.setName("Lion Air");
        
        // Objek airplane lokal untuk tes ini
        Airplane localAirplane = Airplane.builder()
            .id("B737")
            .model("Boeing 737") // <-- PERBAIKAN 2: Menambahkan model
            .build();

        Flight f1_active = Flight.builder()
                .id("GA-001")
                .airline(testAirline)
                .airplane(localAirplane) // Menggunakan airplane lokal
                .originAirport(originAirport) // CGK
                .destinationAirport(destinationAirport) // DPS
                .departureTime(departureTime) // Paling baru
                .arrivalTime(arrivalTime)
                .status(1)
                .isDeleted(false)
                .classes(Collections.emptyList())
                .build();

        Flight f2_active_lion = Flight.builder()
                .id("JT-002")
                .airline(lionAir)
                .airplane(localAirplane) // Menggunakan airplane lokal
                .originAirport(originAirport) // CGK
                .destinationAirport(destinationAirport) // DPS
                .departureTime(departureTime.minusHours(1)) // Lebih awal dari f1
                .arrivalTime(arrivalTime)
                .status(2) // In Flight
                .isDeleted(false)
                .classes(Collections.emptyList())
                .build();
        
        Flight f3_deleted = Flight.builder()
                .id("GA-003")
                .airline(testAirline)
                .airplane(localAirplane) // Menggunakan airplane lokal
                .originAirport(destinationAirport) // DPS
                .destinationAirport(originAirport) // CGK
                .departureTime(departureTime)
                .status(1)
                .isDeleted(true) // Deleted
                .classes(Collections.emptyList())
                .build();

        when(flightRepository.findAll()).thenReturn(List.of(f1_active, f2_active_lion, f3_deleted));

        // 1. Tes tanpa filter (isInactive = null -> default = non-deleted)
        List<FlightResponseDTO> response = flightService.getAllFlights(null, null, null, null, null, null);
        assertEquals(2, response.size());
        assertEquals("JT-002", response.get(0).getFlightNumber()); // f2 (lebih awal)
        assertEquals("GA-001", response.get(1).getFlightNumber()); // f1

        // 2. Tes filter isInactive = "true"
        response = flightService.getAllFlights(null, null, null, null, "true", null);
        assertEquals(1, response.size());
        assertEquals("GA-003", response.get(0).getFlightNumber()); // f3

        // 3. Tes filter origin
        response = flightService.getAllFlights("DPS", null, null, null, "true", null);
        assertEquals(1, response.size());
        assertEquals("GA-003", response.get(0).getFlightNumber()); // f3

        // 4. Tes filter destination
        response = flightService.getAllFlights(null, "DPS", null, null, null, null);
        assertEquals(2, response.size()); // f1, f2

        // 5. Tes filter airline name
        response = flightService.getAllFlights(null, null, "Lion", null, null, null);
        assertEquals(1, response.size());
        assertEquals("JT-002", response.get(0).getFlightNumber()); // f2

        // 6. Tes filter status
        response = flightService.getAllFlights(null, null, null, "1", null, null);
        assertEquals(1, response.size());
        assertEquals("GA-001", response.get(0).getFlightNumber()); // f1

        // 7. Tes filter status (invalid format)
        response = flightService.getAllFlights(null, null, null, "abc", null, null);
        assertEquals(2, response.size()); // Filter diabaikan, kembali ke f1, f2

        // 8. Tes filter keyword (ID)
        response = flightService.getAllFlights(null, null, null, null, null, "jt-002");
        assertEquals(1, response.size());
        assertEquals("JT-002", response.get(0).getFlightNumber()); // f2
    }

    // ===========================================
    // Test untuk getFlight (dan status conversion)
    // ===========================================

    @Test
    @DisplayName("getFlight should return DTO if found")
    void getFlight_Success() {
        // Menguji get sukses (status static)
        testFlight.setDepartureTime(LocalDateTime.now().plusDays(1)); // Jauh di masa depan
        when(flightRepository.findById(flightId)).thenReturn(Optional.of(testFlight));

        FlightResponseDTO response = flightService.getFlight(flightId);

        assertNotNull(response);
        assertEquals(flightId, response.getFlightNumber());
        assertEquals("Scheduled", response.getStatus()); // Tetap Scheduled
        verify(flightRepository, never()).save(any()); // Tidak ada save
    }

    @Test
    @DisplayName("getFlight should return error DTO if not found")
    void getFlight_Failure_NotFound() {
        // Menguji get gagal
        when(flightRepository.findById("INVALID-ID")).thenReturn(Optional.empty());

        FlightResponseDTO response = flightService.getFlight("INVALID-ID");

        assertNotNull(response);
        assertNull(response.getFlightNumber());
        assertTrue(response.getMessage().contains("not found"));
    }

    @Test
    @DisplayName("getFlight status logic: Scheduled (1) -> In Flight (2)")
    void getFlight_Status_Scheduled_To_InFlight() {
        // Menguji transisi status 1 -> 2
        testFlight.setStatus(1); // Scheduled
        testFlight.setDepartureTime(LocalDateTime.now().minusHours(1)); // Sudah berangkat
        testFlight.setArrivalTime(LocalDateTime.now().plusHours(1)); // Belum mendarat

        when(flightRepository.findById(flightId)).thenReturn(Optional.of(testFlight));
        
        FlightResponseDTO response = flightService.getFlight(flightId);

        assertEquals("In Flight", response.getStatus());
        verify(flightRepository).save(testFlight); // HARUS di-save
        assertEquals(2, testFlight.getStatus()); // Objeknya harus diubah
    }

    @Test
    @DisplayName("getFlight status logic: In Flight (2) -> Finished (3)")
    void getFlight_Status_InFlight_To_Finished() {
        // Menguji transisi status 2 -> 3
        testFlight.setStatus(2); // In Flight
        testFlight.setDepartureTime(LocalDateTime.now().minusHours(2)); // Sudah berangkat
        testFlight.setArrivalTime(LocalDateTime.now().minusHours(1)); // Sudah mendarat

        when(flightRepository.findById(flightId)).thenReturn(Optional.of(testFlight));
        
        FlightResponseDTO response = flightService.getFlight(flightId);

        assertEquals("Finished", response.getStatus());
        verify(flightRepository).save(testFlight); // HARUS di-save
        assertEquals(3, testFlight.getStatus()); // Objeknya harus diubah
    }

    @Test
    @DisplayName("getFlight status logic: Delayed (4) -> In Flight (2)")
    void getFlight_Status_Delayed_To_InFlight() {
        // Menguji transisi status 4 -> 2
        testFlight.setStatus(4); // Delayed
        testFlight.setDepartureTime(LocalDateTime.now().minusHours(1)); // Akhirnya berangkat
        testFlight.setArrivalTime(LocalDateTime.now().plusHours(1)); // Belum mendarat

        when(flightRepository.findById(flightId)).thenReturn(Optional.of(testFlight));
        
        FlightResponseDTO response = flightService.getFlight(flightId);

        assertEquals("In Flight", response.getStatus());
        verify(flightRepository).save(testFlight); 
        assertEquals(2, testFlight.getStatus()); 
    }

    // ===========================================
    // Test untuk updateFlight
    // ===========================================

    @Test
    @DisplayName("updateFlight should return updated DTO when successful (No Status Change)")
    void updateFlight_Success() {
        // Menguji update sukses (tidak mengubah status)
        testFlight.setDepartureTime(LocalDateTime.of(2025, 1, 1, 10, 0));
        testFlight.setArrivalTime(LocalDateTime.of(2025, 1, 1, 12, 0));
        testFlight.setStatus(1); // Status awal

        updateDTO.setDepartureTime(LocalDateTime.of(2025, 1, 1, 10, 0)); // Waktu sama
        updateDTO.setArrivalTime(LocalDateTime.of(2025, 1, 1, 12, 30)); // Arrival berubah

        when(flightRepository.findById(flightId)).thenReturn(Optional.of(testFlight));
        
        ArgumentCaptor<Flight> flightCaptor = ArgumentCaptor.forClass(Flight.class);
        when(flightRepository.save(flightCaptor.capture())).thenAnswer(invocation -> invocation.getArgument(0));

        FlightResponseDTO response = flightService.updateFlight(updateDTO);

        assertNotNull(response);
        assertEquals(updateDTO.getTerminal(), response.getTerminal());
        assertEquals(updateDTO.getFacilities(), response.getFacilities());
        
        Flight savedFlight = flightCaptor.getValue();
        assertEquals(updateDTO.getTerminal(), savedFlight.getTerminal());
        // PERBAIKAN 3: Status harusnya 1 (Scheduled), karena waktu departure tidak berubah (tidak 'isAfter')
        assertEquals(1, savedFlight.getStatus()); 
    }

    @Test
    @DisplayName("updateFlight should set status to Delayed (4) if departure time is later")
    void updateFlight_Success_SetStatusDelayed() {
        // Menguji update yang menyebabkan status jadi Delayed
        
        // Buat DTO dengan waktu departure BARU (lebih lambat dari YANG LAMA)
        UpdateFlightDTO delayedUpdateDTO = UpdateFlightDTO.builder()
                .id(flightId)
                .departureTime(testFlight.getDepartureTime().plusMinutes(30)) // Lebih lambat
                .arrivalTime(testFlight.getArrivalTime().plusMinutes(30))
                .build();
        
        when(flightRepository.findById(flightId)).thenReturn(Optional.of(testFlight));
        
        ArgumentCaptor<Flight> flightCaptor = ArgumentCaptor.forClass(Flight.class);
        when(flightRepository.save(flightCaptor.capture())).thenAnswer(invocation -> invocation.getArgument(0));

        flightService.updateFlight(delayedUpdateDTO);
        
        Flight savedFlight = flightCaptor.getValue();
        assertEquals(4, savedFlight.getStatus()); // Status HARUS berubah jadi 4 (Delayed)
    }

    @Test
    @DisplayName("updateFlight should return error DTO if flight not found")
    void updateFlight_Failure_NotFound() {
        // Menguji update gagal karena flight tidak ada
        when(flightRepository.findById(flightId)).thenReturn(Optional.empty());

        FlightResponseDTO response = flightService.updateFlight(updateDTO);

        assertNotNull(response);
        assertNull(response.getFlightNumber());
        assertTrue(response.getMessage().contains("not found"));
        verify(flightRepository, never()).save(any());
    }

    @Test
    @DisplayName("updateFlight should return error DTO if arrival is before departure")
    void updateFlight_Failure_InvalidTime() {
        // Menguji update gagal karena waktu tidak valid
        updateDTO.setArrivalTime(updateDTO.getDepartureTime().minusHours(1)); // Arrival SEBELUM departure

        when(flightRepository.findById(flightId)).thenReturn(Optional.of(testFlight));

        FlightResponseDTO response = flightService.updateFlight(updateDTO);

        assertNotNull(response);
        assertNull(response.getFlightNumber());
        assertTrue(response.getMessage().contains("Departure time must be before arrival time"));
        verify(flightRepository, never()).save(any());
    }

    // ===========================================
    // Test untuk deleteFlight
    // ===========================================

    @Test
    @DisplayName("deleteFlight should succeed and update related entities")
    void deleteFlight_Success() {
        // Menguji delete sukses (Status 1, no active bookings, airplane active)
        
        Booking unpaidBooking = new Booking();
        unpaidBooking.setStatus(2); // Unpaid
        
        Booking cancelledBooking = new Booking();
        cancelledBooking.setStatus(3); // Cancelled
        
        Seat bookedSeat = new Seat();
        bookedSeat.setBooked(true);
        bookedSeat.setPassenger(new Passenger());

        when(flightRepository.findById(flightId)).thenReturn(Optional.of(testFlight)); // Status 1
        when(bookingRepository.findByFlight_Id(flightId)).thenReturn(List.of(unpaidBooking, cancelledBooking));
        when(seatRepository.findByClassFlight_Flight_Id(flightId)).thenReturn(List.of(bookedSeat));
        
        FlightResponseDTO response = flightService.deleteFlight(flightId);

        assertNotNull(response);
        assertEquals("Cancelled", response.getStatus()); // Status baru

        // Verifikasi unpaid booking diubah jadi cancelled
        verify(bookingRepository).save(unpaidBooking);
        assertEquals(3, unpaidBooking.getStatus());

        // Verifikasi seat dibebaskan
        verify(seatRepository).save(bookedSeat);
        assertFalse(bookedSeat.isBooked());
        assertNull(bookedSeat.getPassenger());

        // Verifikasi flight di-cancel (status 5) dan di-save
        verify(flightRepository).save(testFlight);
        assertEquals(5, testFlight.getStatus());
    }

    @Test
    @DisplayName("deleteFlight should return error DTO if flight not found")
    void deleteFlight_Failure_NotFound() {
        // Menguji delete gagal karena flight tidak ada
        when(flightRepository.findById(flightId)).thenReturn(Optional.empty());

        FlightResponseDTO response = flightService.deleteFlight(flightId);

        assertNotNull(response);
        assertNull(response.getFlightNumber());
        assertTrue(response.getMessage().contains("not found"));
    }

    @Test
    @DisplayName("deleteFlight should return error DTO if flight status is not Scheduled or Delayed")
    void deleteFlight_Failure_WrongStatus() {
        // Menguji delete gagal karena status salah (misal: In Flight)
        testFlight.setStatus(2); // In Flight
        when(flightRepository.findById(flightId)).thenReturn(Optional.of(testFlight));

        FlightResponseDTO response = flightService.deleteFlight(flightId);

        assertNotNull(response);
        assertNull(response.getFlightNumber());
        assertTrue(response.getMessage().contains("status is not scheduled/delayed"));
    }

    @Test
    @DisplayName("deleteFlight should return error DTO if active booking exists (Paid)")
    void deleteFlight_Failure_ActiveBooking_Paid() {
        // Menguji delete gagal karena ada booking 'Paid' (1)
        Booking paidBooking = new Booking();
        paidBooking.setStatus(1); // Paid

        when(flightRepository.findById(flightId)).thenReturn(Optional.of(testFlight)); // Status 1
        when(bookingRepository.findByFlight_Id(flightId)).thenReturn(List.of(paidBooking));
        
        FlightResponseDTO response = flightService.deleteFlight(flightId);

        assertNotNull(response);
        assertNull(response.getFlightNumber());
        assertTrue(response.getMessage().contains("active booking"));
    }

    @Test
    @DisplayName("deleteFlight should return error DTO if active booking exists (Rescheduled)")
    void deleteFlight_Failure_ActiveBooking_Rescheduled() {
        // Menguji delete gagal karena ada booking 'Rescheduled' (4)
        Booking rescheduledBooking = new Booking();
        rescheduledBooking.setStatus(4); // Rescheduled

        when(flightRepository.findById(flightId)).thenReturn(Optional.of(testFlight)); // Status 1
        when(bookingRepository.findByFlight_Id(flightId)).thenReturn(List.of(rescheduledBooking));
        
        FlightResponseDTO response = flightService.deleteFlight(flightId);

        assertNotNull(response);
        assertNull(response.getFlightNumber());
        assertTrue(response.getMessage().contains("active booking"));
    }

    @Test
    @DisplayName("deleteFlight should return error DTO if airplane is inactive")
    void deleteFlight_Failure_AirplaneInactive() {
        // Menguji delete gagal karena airplane terkait inaktif
        testFlight.setAirplane(deletedAirplane); // Set airplane inaktif

        when(flightRepository.findById(flightId)).thenReturn(Optional.of(testFlight)); // Status 1
        when(bookingRepository.findByFlight_Id(flightId)).thenReturn(Collections.emptyList()); // No bookings
        
        FlightResponseDTO response = flightService.deleteFlight(flightId);

        assertNotNull(response);
        assertNull(response.getFlightNumber());
        assertTrue(response.getMessage().contains("Airplane associated with this flight"));
    }

    // ===========================================
    // Test untuk getByAirplane
    // ===========================================

    @Test
    @DisplayName("getByAirplane should return list of DTOs")
    void getByAirplane_Success() {
        // Menguji get by airplane id
        when(flightRepository.findByAirplane_Id(airplaneId)).thenReturn(List.of(testFlight));

        List<FlightResponseDTO> responses = flightService.getByAirplane(airplaneId);

        assertNotNull(responses);
        assertEquals(1, responses.size());
        assertEquals(flightId, responses.get(0).getFlightNumber());
    }

    @Test
    @DisplayName("getByAirplane should return empty list if no flights")
    void getByAirplane_Success_Empty() {
        // Menguji get by airplane id (hasil kosong)
        when(flightRepository.findByAirplane_Id(airplaneId)).thenReturn(Collections.emptyList());

        List<FlightResponseDTO> responses = flightService.getByAirplane(airplaneId);

        assertNotNull(responses);
        assertTrue(responses.isEmpty());
    }

    // ===========================================
    // Test untuk getActiveFlightTodayQty
    // ===========================================

    @Test
    @DisplayName("getActiveFlightTodayQty should return count of active flights today")
    void getActiveFlightTodayQty_Success() {
        // Menguji hitung flight aktif hari ini
        
        // Menangkap argumen tanggal
        ArgumentCaptor<LocalDateTime> startCaptor = ArgumentCaptor.forClass(LocalDateTime.class);
        ArgumentCaptor<LocalDateTime> endCaptor = ArgumentCaptor.forClass(LocalDateTime.class);
        ArgumentCaptor<List<Integer>> statusCaptor = ArgumentCaptor.forClass(List.class);

        // Mock return 2 flight
        when(flightRepository.findByDepartureTimeBetweenAndStatusIn(
                startCaptor.capture(), 
                endCaptor.capture(), 
                statusCaptor.capture()
        )).thenReturn(List.of(testFlight, testFlight)); // 2 flight

        int count = flightService.getActiveFlightTodayQty();

        assertEquals(2, count);
        
        // Verifikasi tanggal adalah HARI INI
        assertEquals(LocalDate.now(), startCaptor.getValue().toLocalDate());
        assertEquals(LocalTime.MIN, startCaptor.getValue().toLocalTime());
        
        assertEquals(LocalDate.now(), endCaptor.getValue().toLocalDate());
        assertEquals(LocalTime.MAX, endCaptor.getValue().toLocalTime());

        // Verifikasi status yang dicari (1=Scheduled, 2=In Flight)
        assertEquals(List.of(1, 2), statusCaptor.getValue());
    }
}