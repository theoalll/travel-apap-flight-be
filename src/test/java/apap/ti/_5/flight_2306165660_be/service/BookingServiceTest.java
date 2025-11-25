package apap.ti._5.flight_2306165660_be.service;

import apap.ti._5.flight_2306165660_be.dto.flight.helper.AirportDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.helper.BookingStatisticsDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.helper.PassengerSeatDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.request.booking.AddBookingDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.request.booking.UpdateBookingDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.response.BookingResponseDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.response.PassengerResponseDTO;
import apap.ti._5.flight_2306165660_be.model.*;
import apap.ti._5.flight_2306165660_be.model.flight.Booking;
import apap.ti._5.flight_2306165660_be.model.flight.BookingPassenger;
import apap.ti._5.flight_2306165660_be.model.flight.ClassFlight;
import apap.ti._5.flight_2306165660_be.model.flight.Flight;
import apap.ti._5.flight_2306165660_be.model.flight.Passenger;
import apap.ti._5.flight_2306165660_be.model.flight.Seat;
import apap.ti._5.flight_2306165660_be.repository.*;
import apap.ti._5.flight_2306165660_be.repository.flight.BookingPassengerRepository;
import apap.ti._5.flight_2306165660_be.repository.flight.BookingRepository;
import apap.ti._5.flight_2306165660_be.repository.flight.ClassFlightRepository;
import apap.ti._5.flight_2306165660_be.repository.flight.FlightRepository;
import apap.ti._5.flight_2306165660_be.repository.flight.PassengerRepository;
import apap.ti._5.flight_2306165660_be.repository.flight.SeatRepository;
import apap.ti._5.flight_2306165660_be.service.flight.BookingServiceImplementation;
import apap.ti._5.flight_2306165660_be.service.flight.PassengerService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class BookingServiceTest {

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private FlightRepository flightRepository;

    @Mock
    private ClassFlightRepository classFlightRepository;

    @Mock
    private PassengerRepository passengerRepository;

    @Mock
    private SeatRepository seatRepository;

    @Mock
    private BookingPassengerRepository bookingPassengerRepository;

    @Mock
    private PassengerService passengerService;

    @InjectMocks
    private BookingServiceImplementation bookingService;

    private Flight flight;
    private ClassFlight classFlight;
    private Passenger passenger1;
    private Seat seat1;
    private Booking booking;
    private AddBookingDTO addBookingDTO;
    private UpdateBookingDTO updateBookingDTO;
    private PassengerSeatDTO psDTO1;
    private UUID passengerId1;
    private String flightId;
    private String bookingId;

    @BeforeEach
    void setUp() {
        // Inisialisasi data dummy
        flightId = "GA-XYZ-001";
        bookingId = "GA-XYZ-001-CGK-DPS-001";
        passengerId1 = UUID.randomUUID();

        flight = Flight.builder()
                .id(flightId)
                .status(1) // Scheduled
                .isDeleted(false)
                .originAirport(new AirportDTO("CGK", "Soekarno-Hatta", "Jakarta", "Indonesia"))
                .destinationAirport(new AirportDTO("DPS", "Ngurah Rai", "Denpasar", "Indonesia"))
                .departureTime(LocalDateTime.now().plusDays(1))
                .arrivalTime(LocalDateTime.now().plusDays(1).plusHours(2))
                .terminal("3")
                .gate("A1")
                .build();

        classFlight = ClassFlight.builder()
                .id(1)
                .flight(flight)
                .classType("Economy")
                .price(1000000)
                .availableSeats(100)
                .build();

        passenger1 = Passenger.builder()
                .id(passengerId1)
                .fullName("John Doe")
                .seatList(new ArrayList<>())
                .build();

        seat1 = Seat.builder()
                .id(101)
                .seatCode("GA-XYZ-001-EC001")
                .isBooked(false)
                .classFlight(classFlight)
                .build();

        psDTO1 = new PassengerSeatDTO(passengerId1, 101);

        addBookingDTO = AddBookingDTO.builder()
                .flightId(flightId)
                .classFlightId(1)
                .passangerSeatList(List.of(psDTO1))
                .contactEmail("john@example.com")
                .contactPhone("08123456789")
                .passengerCount(1)
                .build();

        booking = Booking.builder()
                .id(bookingId)
                .flight(flight)
                .classFlight(classFlight)
                .email("john@example.com")
                .phone("08123456789")
                .passengerCount(1)
                .status(1) // Paid
                .totalPrice(1000000)
                .isDeleted(false)
                .build();
        
        updateBookingDTO = UpdateBookingDTO.builder()
                .id(bookingId)
                .classFlightId(1)
                .contactEmail("john.new@example.com")
                .contactPhone("0811111111")
                .passengerCount(1)
                .passangerSeatList(List.of(psDTO1))
                .build();
    }

    // --- createBooking Tests ---

    @Test
    void createBooking_Success() {
        // Menguji skenario sukses pembuatan booking
        when(flightRepository.findById(flightId)).thenReturn(Optional.of(flight));
        when(classFlightRepository.findById(1)).thenReturn(Optional.of(classFlight));
        when(passengerRepository.findById(passengerId1)).thenReturn(Optional.of(passenger1));
        when(seatRepository.findById(101)).thenReturn(Optional.of(seat1));
        when(bookingRepository.findByIdStartingWith(anyString())).thenReturn(Collections.emptyList());
        when(bookingRepository.save(any(Booking.class))).thenReturn(booking);
        when(passengerService.convertToPassengerResponseDTO(any(Passenger.class), anyString())).thenReturn(new PassengerResponseDTO());

        BookingResponseDTO response = bookingService.createBooking(addBookingDTO);

        assertNotNull(response);
        assertEquals("Successfully create a new booking.", response.getMessage());
        assertEquals(bookingId, response.getId());
        assertTrue(seat1.isBooked());
        assertEquals(passenger1, seat1.getPassenger());
        verify(seatRepository, times(1)).save(seat1);
        verify(passengerRepository, times(1)).save(passenger1);
        verify(bookingRepository, times(1)).save(any(Booking.class));
        verify(bookingPassengerRepository, times(1)).save(any(BookingPassenger.class));
    }

    @Test
    void createBooking_FlightNotFound() {
        // Menguji jika flight tidak ditemukan
        when(flightRepository.findById(flightId)).thenReturn(Optional.empty());

        BookingResponseDTO response = bookingService.createBooking(addBookingDTO);

        assertNotNull(response);
        assertTrue(response.getMessage().contains("Flight associated with this booking (" + flightId + " not found."));
        verify(bookingRepository, never()).save(any());
    }

    @Test
    void createBooking_FlightNotScheduled() {
        // Menguji jika status flight bukan 'scheduled' (status != 1)
        flight.setStatus(2); // In Flight
        when(flightRepository.findById(flightId)).thenReturn(Optional.of(flight));

        BookingResponseDTO response = bookingService.createBooking(addBookingDTO);

        assertNotNull(response);
        assertTrue(response.getMessage().contains("is not scheduled."));
        verify(bookingRepository, never()).save(any());
    }

    @Test
    void createBooking_FlightIsDeleted() {
        // Menguji jika flight sudah dihapus (isDeleted = true)
        flight.setDeleted(true);
        when(flightRepository.findById(flightId)).thenReturn(Optional.of(flight));

        BookingResponseDTO response = bookingService.createBooking(addBookingDTO);

        assertNotNull(response);
        assertTrue(response.getMessage().contains("is cancelled/deleted."));
        verify(bookingRepository, never()).save(any());
    }

    @Test
    void createBooking_ClassFlightNotFound() {
        // Menguji jika class flight tidak ditemukan
        when(flightRepository.findById(flightId)).thenReturn(Optional.of(flight));
        when(classFlightRepository.findById(1)).thenReturn(Optional.empty());

        BookingResponseDTO response = bookingService.createBooking(addBookingDTO);

        assertNotNull(response);
        assertTrue(response.getMessage().contains("Flight class associated with this booking (1 not found."));
        verify(bookingRepository, never()).save(any());
    }

    @Test
    void createBooking_NoPassengers() {
        // Menguji jika tidak ada penumpang (passenger list size <= 0)
        addBookingDTO.setPassangerSeatList(Collections.emptyList());
        when(flightRepository.findById(flightId)).thenReturn(Optional.of(flight));
        when(classFlightRepository.findById(1)).thenReturn(Optional.of(classFlight));

        BookingResponseDTO response = bookingService.createBooking(addBookingDTO);

        assertNotNull(response);
        assertTrue(response.getMessage().contains("minimum 1 passenger"));
        verify(bookingRepository, never()).save(any());
    }

    @Test
    void createBooking_TooManyPassengers() {
        // Menguji jika penumpang lebih dari 10
        List<PassengerSeatDTO> tooManyPassengers = new ArrayList<>();
        for (int i = 0; i < 11; i++) {
            tooManyPassengers.add(psDTO1);
        }
        addBookingDTO.setPassangerSeatList(tooManyPassengers);
        when(flightRepository.findById(flightId)).thenReturn(Optional.of(flight));
        when(classFlightRepository.findById(1)).thenReturn(Optional.of(classFlight));

        BookingResponseDTO response = bookingService.createBooking(addBookingDTO);

        assertNotNull(response);
        assertTrue(response.getMessage().contains("maximum 10 passenger"));
        verify(bookingRepository, never()).save(any());
    }

    @Test
    void createBooking_PassengerNotFound() {
        // Menguji jika salah satu passenger tidak ditemukan
        when(flightRepository.findById(flightId)).thenReturn(Optional.of(flight));
        when(classFlightRepository.findById(1)).thenReturn(Optional.of(classFlight));
        when(passengerRepository.findById(passengerId1)).thenReturn(Optional.empty());

        BookingResponseDTO response = bookingService.createBooking(addBookingDTO);

        assertNotNull(response);
        assertTrue(response.getMessage().contains("Passenger associated with this booking (" + passengerId1 + " not found."));
        verify(bookingRepository, never()).save(any());
    }

    @Test
    void createBooking_SeatNotFound() {
        // Menguji jika seat yang dipilih tidak ditemukan
        when(flightRepository.findById(flightId)).thenReturn(Optional.of(flight));
        when(classFlightRepository.findById(1)).thenReturn(Optional.of(classFlight));
        when(passengerRepository.findById(passengerId1)).thenReturn(Optional.of(passenger1));
        when(seatRepository.findById(101)).thenReturn(Optional.empty());

        BookingResponseDTO response = bookingService.createBooking(addBookingDTO);

        assertNotNull(response);
        assertTrue(response.getMessage().contains("Seat selected is not found."));
        verify(bookingRepository, never()).save(any());
    }

    @Test
    void createBooking_SeatAlreadyBooked() {
        // Menguji jika seat yang dipilih sudah dibooking
        seat1.setBooked(true);
        when(flightRepository.findById(flightId)).thenReturn(Optional.of(flight));
        when(classFlightRepository.findById(1)).thenReturn(Optional.of(classFlight));
        when(passengerRepository.findById(passengerId1)).thenReturn(Optional.of(passenger1));
        when(seatRepository.findById(101)).thenReturn(Optional.of(seat1));

        BookingResponseDTO response = bookingService.createBooking(addBookingDTO);

        assertNotNull(response);
        assertTrue(response.getMessage().contains("is already booked."));
        verify(bookingRepository, never()).save(any());
    }

     @Test
    void createBooking_Success_WithExistingId() {
        // Menguji pembuatan ID booking jika sudah ada prefix yang sama
        Booking existingBooking = Booking.builder().id("GA-XYZ-001-CGK-DPS-001").build();
        when(flightRepository.findById(flightId)).thenReturn(Optional.of(flight));
        when(classFlightRepository.findById(1)).thenReturn(Optional.of(classFlight));
        when(passengerRepository.findById(passengerId1)).thenReturn(Optional.of(passenger1));
        when(seatRepository.findById(101)).thenReturn(Optional.of(seat1));
        when(bookingRepository.findByIdStartingWith(anyString())).thenReturn(List.of(existingBooking));
        
        // Mock save untuk menangkap argumen
        Booking newBooking = booking;
        newBooking.setId("GA-XYZ-001-CGK-DPS-002"); // ID yang diharapkan
        when(bookingRepository.save(any(Booking.class))).thenReturn(newBooking);
        when(passengerService.convertToPassengerResponseDTO(any(Passenger.class), anyString())).thenReturn(new PassengerResponseDTO());

        BookingResponseDTO response = bookingService.createBooking(addBookingDTO);

        ArgumentCaptor<Booking> bookingCaptor = ArgumentCaptor.forClass(Booking.class);
        verify(bookingRepository).save(bookingCaptor.capture());
        
        assertEquals("GA-XYZ-001-CGK-DPS-002", bookingCaptor.getValue().getId());
        assertEquals("GA-XYZ-001-CGK-DPS-002", response.getId());
    }

    // --- getAllBooking Tests ---

    @Test
    void getAllBooking_Success() {
        // Menguji pengambilan semua booking
        when(bookingRepository.findAll()).thenReturn(List.of(booking));
        when(bookingPassengerRepository.findByBooking_Id(bookingId)).thenReturn(Collections.emptyList());
        when(passengerService.convertToPassengerResponseDTO(any(Passenger.class), anyString())).thenReturn(new PassengerResponseDTO());

        List<BookingResponseDTO> responses = bookingService.getAllBooking();

        assertNotNull(responses);
        assertEquals(1, responses.size());
        assertEquals(bookingId, responses.get(0).getId());
    }

    @Test
    void getAllBooking_Empty() {
        // Menguji jika tidak ada booking
        when(bookingRepository.findAll()).thenReturn(Collections.emptyList());

        List<BookingResponseDTO> responses = bookingService.getAllBooking();

        assertNotNull(responses);
        assertTrue(responses.isEmpty());
    }

    // --- getBooking Tests ---

    @Test
    void getBooking_Success() {
        // Menguji pengambilan booking by ID
        when(bookingRepository.findById(bookingId)).thenReturn(Optional.of(booking));
        when(bookingPassengerRepository.findByBooking_Id(bookingId)).thenReturn(Collections.emptyList());
        when(passengerService.convertToPassengerResponseDTO(any(Passenger.class), anyString())).thenReturn(new PassengerResponseDTO());

        BookingResponseDTO response = bookingService.getBooking(bookingId);

        assertNotNull(response);
        assertEquals(bookingId, response.getId());
        assertTrue(response.getMessage().contains("Booking data retrieved successfully"));
    }

    @Test
    void getBooking_NotFound() {
        // Menguji jika booking by ID tidak ditemukan
        when(bookingRepository.findById(bookingId)).thenReturn(Optional.empty());

        BookingResponseDTO response = bookingService.getBooking(bookingId);

        assertNotNull(response);
        assertNull(response.getId());
        assertTrue(response.getMessage().contains("not found."));
    }

    // --- updateBooking Tests ---

    @Test
    void updateBooking_Success() {
        // Menguji skenario sukses update booking
        when(bookingRepository.findById(bookingId)).thenReturn(Optional.of(booking));
        when(classFlightRepository.findById(1)).thenReturn(Optional.of(classFlight));
        when(passengerRepository.existsById(passengerId1)).thenReturn(true);
        when(bookingPassengerRepository.findByBooking_Id(bookingId)).thenReturn(Collections.emptyList()); // Kursi lama tidak ada
        when(seatRepository.findById(101)).thenReturn(Optional.of(seat1));
        when(passengerRepository.findById(passengerId1)).thenReturn(Optional.of(passenger1));
        when(bookingRepository.save(any(Booking.class))).thenReturn(booking);
        when(passengerService.convertToPassengerResponseDTO(any(Passenger.class), anyString())).thenReturn(new PassengerResponseDTO());

        BookingResponseDTO response = bookingService.updateBooking(updateBookingDTO);

        assertNotNull(response);
        assertTrue(response.getMessage().contains("Successfully updated booking"));
        assertEquals("john.new@example.com", booking.getEmail());
        verify(bookingRepository, times(1)).save(booking);
        verify(bookingPassengerRepository, times(1)).save(any(BookingPassenger.class));
    }

    @Test
    void updateBooking_BookingNotFound() {
        // Menguji jika booking tidak ditemukan
        when(bookingRepository.findById(bookingId)).thenReturn(Optional.empty());

        BookingResponseDTO response = bookingService.updateBooking(updateBookingDTO);

        assertNotNull(response);
        assertTrue(response.getMessage().contains("Booking with id " + bookingId + " is not found."));
    }

    @Test
    void updateBooking_BookingStatusInvalid() {
        // Menguji jika status booking tidak valid (sudah cancel/rescheduled)
        booking.setStatus(3); // Cancelled
        when(bookingRepository.findById(bookingId)).thenReturn(Optional.of(booking));

        BookingResponseDTO response = bookingService.updateBooking(updateBookingDTO);

        assertNotNull(response);
        assertTrue(response.getMessage().contains("is cancelled/rescheduled."));
    }

    @Test
    void updateBooking_FlightStatusInvalid() {
        // Menguji jika status flight tidak valid (sudah terbang/selesai)
        flight.setStatus(3); // Finished
        when(bookingRepository.findById(bookingId)).thenReturn(Optional.of(booking));

        BookingResponseDTO response = bookingService.updateBooking(updateBookingDTO);

        assertNotNull(response);
        assertTrue(response.getMessage().contains("is already in flight/finished/cancelled."));
    }

    @Test
    void updateBooking_ClassFlightNotFound() {
        // Menguji jika class flight baru tidak ditemukan
        when(bookingRepository.findById(bookingId)).thenReturn(Optional.of(booking));
        when(classFlightRepository.findById(1)).thenReturn(Optional.empty());

        BookingResponseDTO response = bookingService.updateBooking(updateBookingDTO);

        assertNotNull(response);
        assertTrue(response.getMessage().contains("Flight class with id 1 not found."));
    }

    @Test
    void updateBooking_NoPassengers() {
        // Menguji jika update tidak menyertakan penumpang
        updateBookingDTO.setPassangerSeatList(Collections.emptyList());
        when(bookingRepository.findById(bookingId)).thenReturn(Optional.of(booking));
        when(classFlightRepository.findById(1)).thenReturn(Optional.of(classFlight));

        BookingResponseDTO response = bookingService.updateBooking(updateBookingDTO);

        assertNotNull(response);
        assertTrue(response.getMessage().contains("minimum 1 passenger."));
    }

    @Test
    void updateBooking_TooManyPassengers() {
        // Menguji jika update penumpang > 10
        List<PassengerSeatDTO> tooMany = new ArrayList<>();
        for (int i = 0; i < 11; i++) tooMany.add(psDTO1);
        updateBookingDTO.setPassangerSeatList(tooMany);

        when(bookingRepository.findById(bookingId)).thenReturn(Optional.of(booking));
        when(classFlightRepository.findById(1)).thenReturn(Optional.of(classFlight));

        BookingResponseDTO response = bookingService.updateBooking(updateBookingDTO);

        assertNotNull(response);
        assertTrue(response.getMessage().contains("Maximum 10 passengers allowed."));
    }

    @Test
    void updateBooking_NotEnoughSeats() {
        // Menguji jika kursi tidak cukup (nambah penumpang)
        classFlight.setAvailableSeats(0); // Kursi habis
        booking.setPassengerCount(1);
        
        Passenger passenger2 = Passenger.builder().id(UUID.randomUUID()).build();
        PassengerSeatDTO psDTO2 = new PassengerSeatDTO(passenger2.getId(), 102);
        updateBookingDTO.setPassangerSeatList(List.of(psDTO1, psDTO2)); // Nambah jadi 2

        when(bookingRepository.findById(bookingId)).thenReturn(Optional.of(booking));
        when(classFlightRepository.findById(1)).thenReturn(Optional.of(classFlight));

        BookingResponseDTO response = bookingService.updateBooking(updateBookingDTO);

        assertNotNull(response);
        assertTrue(response.getMessage().contains("Not enough seats available"));
    }

    @Test
    void updateBooking_PassengerNotFound() {
        // Menguji jika penumpang baru tidak ditemukan
        when(bookingRepository.findById(bookingId)).thenReturn(Optional.of(booking));
        when(classFlightRepository.findById(1)).thenReturn(Optional.of(classFlight));
        when(passengerRepository.existsById(passengerId1)).thenReturn(false);

        BookingResponseDTO response = bookingService.updateBooking(updateBookingDTO);

        assertNotNull(response);
        assertTrue(response.getMessage().contains("Passenger with id " + passengerId1 + " not found."));
    }

    @Test
    void updateBooking_NewSeatNotFound() {
        // Menguji jika kursi baru tidak ditemukan
        when(bookingRepository.findById(bookingId)).thenReturn(Optional.of(booking));
        when(classFlightRepository.findById(1)).thenReturn(Optional.of(classFlight));
        when(passengerRepository.existsById(passengerId1)).thenReturn(true);
        when(bookingPassengerRepository.findByBooking_Id(bookingId)).thenReturn(Collections.emptyList());
        when(seatRepository.findById(101)).thenReturn(Optional.empty()); // Kursi baru tidak ada

        BookingResponseDTO response = bookingService.updateBooking(updateBookingDTO);

        assertNotNull(response);
        assertTrue(response.getMessage().contains("Seat with id 101 not found."));
    }

    @Test
    void updateBooking_NewSeatAlreadyBooked() {
        // Menguji jika kursi baru sudah dibooking
        seat1.setBooked(true);
        when(bookingRepository.findById(bookingId)).thenReturn(Optional.of(booking));
        when(classFlightRepository.findById(1)).thenReturn(Optional.of(classFlight));
        when(passengerRepository.existsById(passengerId1)).thenReturn(true);
        when(bookingPassengerRepository.findByBooking_Id(bookingId)).thenReturn(Collections.emptyList());
        when(seatRepository.findById(101)).thenReturn(Optional.of(seat1)); // Kursi baru sudah booked

        BookingResponseDTO response = bookingService.updateBooking(updateBookingDTO);

        assertNotNull(response);
        assertTrue(response.getMessage().contains("Seat " + seat1.getSeatCode() + " is already booked."));
    }

    @Test
    void updateBooking_Success_WithOldSeatRemoval() {
        // Menguji skenario sukses update dengan melepas kursi lama
        Seat oldSeat = Seat.builder().id(100).classFlight(classFlight).isBooked(true).passenger(passenger1).build();
        passenger1.setSeatList(new ArrayList<>(List.of(oldSeat)));
        BookingPassenger oldBp = BookingPassenger.builder().booking(booking).passenger(passenger1).build();

        when(bookingRepository.findById(bookingId)).thenReturn(Optional.of(booking));
        when(classFlightRepository.findById(1)).thenReturn(Optional.of(classFlight));
        when(passengerRepository.existsById(passengerId1)).thenReturn(true);
        when(bookingPassengerRepository.findByBooking_Id(bookingId)).thenReturn(List.of(oldBp)); // Ada kursi lama
        when(seatRepository.findById(101)).thenReturn(Optional.of(seat1)); // Kursi baru
        when(passengerRepository.findById(passengerId1)).thenReturn(Optional.of(passenger1));
        when(bookingRepository.save(any(Booking.class))).thenReturn(booking);
        when(passengerService.convertToPassengerResponseDTO(any(Passenger.class), anyString())).thenReturn(new PassengerResponseDTO());

        BookingResponseDTO response = bookingService.updateBooking(updateBookingDTO);

        assertNotNull(response);
        assertTrue(response.getMessage().contains("Successfully updated booking"));
        assertFalse(oldSeat.isBooked()); // Kursi lama seharusnya sudah tidak dibooked
        assertNull(oldSeat.getPassenger());
        verify(seatRepository, times(1)).save(oldSeat); // Verifikasi kursi lama di-save
        verify(seatRepository, times(1)).save(seat1); // Verifikasi kursi baru di-save
        verify(bookingPassengerRepository, times(1)).delete(oldBp); // Verifikasi bp lama dihapus
    }


    // --- deleteBooking Tests ---

    @Test
    void deleteBooking_Success() {
        // Menguji sukses cancel booking
        when(bookingRepository.findById(bookingId)).thenReturn(Optional.of(booking));

        BookingResponseDTO response = bookingService.deleteBooking(bookingId);

        assertNotNull(response);
        assertTrue(response.getMessage().contains("Successfully cancel booking"));
        assertEquals(3, booking.getStatus()); // Status jadi 'cancelled'
        assertTrue(booking.isDeleted());
        verify(bookingRepository, times(1)).save(booking);
    }

    @Test
    void deleteBooking_NotFound() {
        // Menguji jika booking tidak ditemukan
        when(bookingRepository.findById(bookingId)).thenReturn(Optional.empty());

        BookingResponseDTO response = bookingService.deleteBooking(bookingId);

        assertNotNull(response);
        assertTrue(response.getMessage().contains("Booking with id " + bookingId + " is not found."));
    }

    @Test
    void deleteBooking_StatusInvalid() {
        // Menguji jika status booking sudah invalid (cth: 3 = cancelled)
        booking.setStatus(3);
        when(bookingRepository.findById(bookingId)).thenReturn(Optional.of(booking));

        BookingResponseDTO response = bookingService.deleteBooking(bookingId);

        assertNotNull(response);
        assertTrue(response.getMessage().contains("Booking is cancelled/rescheduled."));
    }

    @Test
    void deleteBooking_FlightStatusInvalid() {
        // Menguji jika status flight sudah invalid (cth: 3 = finished)
        flight.setStatus(3);
        when(bookingRepository.findById(bookingId)).thenReturn(Optional.of(booking));

        BookingResponseDTO response = bookingService.deleteBooking(bookingId);

        assertNotNull(response);
        assertTrue(response.getMessage().contains("Flight is not scheduled/delayed."));
    }

    @Test
    void deleteBooking_CatchesException() {
        // Menguji jika terjadi exception saat delete
        when(bookingRepository.findById(bookingId)).thenThrow(new RuntimeException("Database Error"));

        BookingResponseDTO response = bookingService.deleteBooking(bookingId);

        assertNotNull(response);
        assertTrue(response.getMessage().contains("Server error: Database Error"));
    }

    // --- generateBookingStatistics Tests ---

    @Test
    void generateBookingStatistics_Success() {
        // Menguji pembuatan statistik dengan data
        Booking booking2 = Booking.builder().id("BK2").flight(flight).status(1).totalPrice(500000).build();
        Booking booking3 = Booking.builder().id("BK3").flight(flight).status(3).totalPrice(200000).build(); // Cancelled
        when(bookingRepository.findByCreatedAtBetween(any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(List.of(booking, booking2, booking3));

        BookingStatisticsDTO stats = bookingService.generateBookingStatistics(11, 2025); // November 2025

        assertNotNull(stats);
        assertEquals(3, stats.getTotalBooking());
        assertEquals(1500000, stats.getTotalRevenue()); // 1,000,000 + 500,000
        assertEquals(flightId, stats.getTopPerformanceFlight());
        assertEquals(2, stats.getTopPerformanceFlightBookings()); // booking 1 & 2
        assertEquals("November", stats.getMonth());
    }

    @Test
    void generateBookingStatistics_NoData() {
        // Menguji pembuatan statistik jika tidak ada data
        when(bookingRepository.findByCreatedAtBetween(any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(Collections.emptyList());

        BookingStatisticsDTO stats = bookingService.generateBookingStatistics(11, 2025);

        assertNotNull(stats);
        assertEquals(0, stats.getTotalBooking());
        assertEquals(0, stats.getTotalRevenue());
        assertEquals("Tidak ada data", stats.getTopPerformanceFlight());
        assertEquals(0, stats.getTopPerformanceFlightBookings());
    }

     @Test
    void generateBookingStatistics_OnlyCancelled() {
        // Menguji statistik jika semua booking dicancel
        booking.setStatus(3); // Cancelled
        when(bookingRepository.findByCreatedAtBetween(any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(List.of(booking));

        BookingStatisticsDTO stats = bookingService.generateBookingStatistics(11, 2025);

        assertNotNull(stats);
        assertEquals(1, stats.getTotalBooking());
        assertEquals(0, stats.getTotalRevenue()); // Revenue 0
        assertEquals("Tidak ada data", stats.getTopPerformanceFlight());
        assertEquals(0, stats.getTopPerformanceFlightBookings());
    }


    // --- getBookingCreatedTodayQty Tests ---

    @Test
    void getBookingCreatedTodayQty_Success() {
        // Menguji pengambilan jumlah booking hari ini
        when(bookingRepository.countByCreatedAtBetween(
                eq(LocalDate.now().atStartOfDay()),
                any(LocalDateTime.class) // Tidak bisa mock LocalTime.MAX
        )).thenReturn(5);
        
        // Karena LocalTime.MAX sulit di-mock, kita gunakan any() untuk endOfDay
         when(bookingRepository.countByCreatedAtBetween(
            any(LocalDateTime.class),
            any(LocalDateTime.class)
        )).thenReturn(5);

        int count = bookingService.getBookingCreatedTodayQty();

        assertEquals(5, count);
    }
}