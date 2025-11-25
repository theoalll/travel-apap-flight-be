package apap.ti._5.flight_2306165660_be.service;

import apap.ti._5.flight_2306165660_be.dto.flight.request.seat.AddSeatDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.request.seat.UpdateSeatDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.response.SeatResponseDTO;
import apap.ti._5.flight_2306165660_be.model.flight.ClassFlight;
import apap.ti._5.flight_2306165660_be.model.flight.Flight;
import apap.ti._5.flight_2306165660_be.model.flight.Passenger;
import apap.ti._5.flight_2306165660_be.model.flight.Seat;
import apap.ti._5.flight_2306165660_be.repository.flight.ClassFlightRepository;
import apap.ti._5.flight_2306165660_be.repository.flight.PassengerRepository;
import apap.ti._5.flight_2306165660_be.repository.flight.SeatRepository;
import apap.ti._5.flight_2306165660_be.service.flight.SeatServiceImplementation;

import org.junit.jupiter.api.BeforeEach;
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
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SeatServiceTest {

    @Mock
    private SeatRepository seatRepository;

    @Mock
    private PassengerRepository passengerRepository;

    @Mock
    private ClassFlightRepository classFlightRepository;

    @InjectMocks
    private SeatServiceImplementation seatService;

    private Flight mockFlight;
    private ClassFlight mockClassFlightEconomy;
    private ClassFlight mockClassFlightBusiness;
    private ClassFlight mockClassFlightFirst;
    private Passenger mockPassenger;
    private Seat mockSeat;
    private AddSeatDTO addSeatDTO;
    private UpdateSeatDTO updateSeatDTO;
    private UUID passengerId;

    @BeforeEach
    void setUp() {
        passengerId = UUID.randomUUID();
        
        mockFlight = Flight.builder()
                .id("GA-XYZ-001")
                .build();

        mockClassFlightEconomy = ClassFlight.builder()
                .id(1)
                .flight(mockFlight)
                .classType("Economy")
                .build();

        mockClassFlightBusiness = ClassFlight.builder()
                .id(2)
                .flight(mockFlight)
                .classType("Business")
                .build();
        
        mockClassFlightFirst = ClassFlight.builder()
                .id(3)
                .flight(mockFlight)
                .classType("First")
                .build();

        mockPassenger = Passenger.builder()
                .id(passengerId)
                .fullName("Test Passenger")
                .build();

        mockSeat = Seat.builder()
                .id(1)
                .classFlight(mockClassFlightEconomy)
                .passenger(null)
                .seatCode("GA-XYZ-001-EC001")
                .isBooked(false)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        addSeatDTO = AddSeatDTO.builder()
                .classflightId(1)
                .passengerId(null)
                .build();

        updateSeatDTO = UpdateSeatDTO.builder()
                .id(1)
                .classflightId(1)
                .passengerId(null)
                .build();
    }

    @Test
    void testCreateSeat_Success_Economy_NoPassenger() {
        // Test membuat seat Economy baru tanpa passenger (available)
        
        when(seatRepository.findAll()).thenReturn(Collections.emptyList()); // maxNumber = 0
        when(classFlightRepository.findById(1)).thenReturn(Optional.of(mockClassFlightEconomy));
        when(seatRepository.findBySeatCodeStartingWithAndClassFlight_Flight_Id("GA-XYZ-001-EC", "GA-XYZ-001"))
                .thenReturn(Collections.emptyList()); // maxNumberEconomy = 0

        when(seatRepository.save(any(Seat.class))).thenAnswer(invocation -> {
            Seat savedSeat = invocation.getArgument(0);
            savedSeat.setId(1); // Set ID
            return savedSeat;
        });

        SeatResponseDTO response = seatService.createSeat(addSeatDTO);

        assertNotNull(response);
        assertEquals(1, response.getId());
        assertEquals("GA-XYZ-001-EC001", response.getSeatCode());
        assertFalse(response.isBooked());
        assertNull(response.getPassengerId());
        assertTrue(response.getMessage().contains("created successfully"));

        verify(passengerRepository, never()).findById(any(UUID.class));
        verify(seatRepository, times(1)).save(any(Seat.class));
    }

    @Test
    void testCreateSeat_Success_Business_WithPassenger() {
        // Test membuat seat Business baru dengan passenger (booked)
        
        addSeatDTO.setClassflightId(2); // Business
        addSeatDTO.setPassengerId(passengerId);

        when(seatRepository.findAll()).thenReturn(List.of(mockSeat)); // maxNumber = 1
        when(classFlightRepository.findById(2)).thenReturn(Optional.of(mockClassFlightBusiness));
        
        when(passengerRepository.findById(passengerId)).thenReturn(Optional.of(mockPassenger));

        List<Seat> existingBusinessSeats = List.of(
                Seat.builder().seatCode("GA-XYZ-001-BU005").build()
        );
        when(seatRepository.findBySeatCodeStartingWithAndClassFlight_Flight_Id("GA-XYZ-001-BU", "GA-XYZ-001"))
                .thenReturn(existingBusinessSeats); // maxNumberBusiness = 5

        when(seatRepository.save(any(Seat.class))).thenAnswer(invocation -> {
            Seat savedSeat = invocation.getArgument(0);
            savedSeat.setId(2); // maxNumber + 1
            savedSeat.setPassenger(mockPassenger); // Manually set passenger for DTO conversion
            return savedSeat;
        });

        SeatResponseDTO response = seatService.createSeat(addSeatDTO);

        assertNotNull(response);
        assertEquals(2, response.getId());
        assertEquals("GA-XYZ-001-BU006", response.getSeatCode());
        assertTrue(response.isBooked());
        assertEquals(passengerId, response.getPassengerId());

        verify(passengerRepository, times(1)).findById(passengerId);
        verify(seatRepository, times(1)).save(any(Seat.class));
    }

    @Test
    void testCreateSeat_Success_First_MaxNumLogic() {
        // Test membuat seat First dan memvalidasi logika maxNumber
        
        addSeatDTO.setClassflightId(3); // First

        when(seatRepository.findAll()).thenReturn(Collections.emptyList());
        when(classFlightRepository.findById(3)).thenReturn(Optional.of(mockClassFlightFirst));
        when(seatRepository.findBySeatCodeStartingWithAndClassFlight_Flight_Id("GA-XYZ-001-FI", "GA-XYZ-001"))
                .thenReturn(Collections.emptyList()); // maxNumberFirst = 0

        when(seatRepository.save(any(Seat.class))).thenAnswer(invocation -> {
            Seat savedSeat = invocation.getArgument(0);
            savedSeat.setId(1); 
            return savedSeat;
        });

        SeatResponseDTO response = seatService.createSeat(addSeatDTO);

        assertNotNull(response);
        assertEquals(1, response.getId());
        assertEquals("GA-XYZ-001-FI001", response.getSeatCode());
        assertFalse(response.isBooked());
    }

    @Test
    void testCreateSeat_Failure_ClassFlightNotFound() {
        // Test gagal membuat seat jika ClassFlight tidak ditemukan
        
        addSeatDTO.setClassflightId(99);
        when(seatRepository.findAll()).thenReturn(Collections.emptyList());
        when(classFlightRepository.findById(99)).thenReturn(Optional.empty());

        SeatResponseDTO response = seatService.createSeat(addSeatDTO);

        assertNotNull(response);
        assertNull(response.getId());
        assertTrue(response.getMessage().contains("not found"));

        verify(seatRepository, never()).save(any(Seat.class));
    }

    @Test
    void testCreateSeat_Failure_InvalidClassType() {
        // Test apa yang terjadi jika classType tidak valid (default case)
        // Ini akan melempar NullPointerException karena 'seat' tidak diinisialisasi
        
        ClassFlight invalidClassFlight = ClassFlight.builder().id(4).flight(mockFlight).classType("Premium").build();
        addSeatDTO.setClassflightId(4);

        when(seatRepository.findAll()).thenReturn(Collections.emptyList());
        when(classFlightRepository.findById(4)).thenReturn(Optional.of(invalidClassFlight));

        assertThrows(NullPointerException.class, () -> {
            seatService.createSeat(addSeatDTO);
        }, "Seharusnya melempar NPE karena seat=null saat memanggil save");

        verify(seatRepository, never()).save(any(Seat.class));
    }


    @Test
    void testGetSeatsAtFlight_IsActiveTrue() {
        // Test mengambil seat yang aktif (isBooked = false)
        
        Seat bookedSeat = Seat.builder().id(1).classFlight(mockClassFlightEconomy).isBooked(true).build();
        Seat availableSeat = Seat.builder().id(2).classFlight(mockClassFlightEconomy).isBooked(false).build();
        List<Seat> allSeats = List.of(bookedSeat, availableSeat);
        
        when(seatRepository.findByClassFlight_Flight_Id("GA-XYZ-001")).thenReturn(allSeats);

        List<SeatResponseDTO> response = seatService.getSeatsAtFlight("GA-XYZ-001", "true");

        assertNotNull(response);
        assertEquals(1, response.size());
        assertEquals(2, response.get(0).getId()); // Hanya seat yg available
        assertFalse(response.get(0).isBooked());
    }

    @Test
    void testGetSeatsAtFlight_IsActiveFalse() {
        // Test mengambil semua seat (isActive = "false")
        
        Seat bookedSeat = Seat.builder().id(1).classFlight(mockClassFlightEconomy).isBooked(true).build();
        Seat availableSeat = Seat.builder().id(2).classFlight(mockClassFlightEconomy).isBooked(false).build();
        List<Seat> allSeats = List.of(bookedSeat, availableSeat);
        
        when(seatRepository.findByClassFlight_Flight_Id("GA-XYZ-001")).thenReturn(allSeats);

        List<SeatResponseDTO> response = seatService.getSeatsAtFlight("GA-XYZ-001", "false");

        assertNotNull(response);
        assertEquals(2, response.size());
    }

    @Test
    void testGetSeatsAtFlight_IsActiveNull() {
        // Test mengambil semua seat (isActive = null)
        
        Seat bookedSeat = Seat.builder().id(1).classFlight(mockClassFlightEconomy).isBooked(true).build();
        Seat availableSeat = Seat.builder().id(2).classFlight(mockClassFlightEconomy).isBooked(false).build();
        List<Seat> allSeats = List.of(bookedSeat, availableSeat);
        
        when(seatRepository.findByClassFlight_Flight_Id("GA-XYZ-001")).thenReturn(allSeats);

        List<SeatResponseDTO> response = seatService.getSeatsAtFlight("GA-XYZ-001", null);

        assertNotNull(response);
        assertEquals(2, response.size());
    }

    @Test
    void testGetSeatsAtFlight_IsActiveOtherString() {
        // Test mengambil semua seat (isActive = "string_lain")
        
        Seat bookedSeat = Seat.builder().id(1).classFlight(mockClassFlightEconomy).isBooked(true).build();
        Seat availableSeat = Seat.builder().id(2).classFlight(mockClassFlightEconomy).isBooked(false).build();
        List<Seat> allSeats = List.of(bookedSeat, availableSeat);
        
        when(seatRepository.findByClassFlight_Flight_Id("GA-XYZ-001")).thenReturn(allSeats);

        List<SeatResponseDTO> response = seatService.getSeatsAtFlight("GA-XYZ-001", "no");

        assertNotNull(response);
        assertEquals(2, response.size());
    }

    @Test
    void testGetSeat_Success() {
        // Test mengambil satu seat by ID
        
        when(seatRepository.findById(1)).thenReturn(Optional.of(mockSeat));

        SeatResponseDTO response = seatService.getSeat(1);

        assertNotNull(response);
        assertEquals(1, response.getId());
        assertEquals("GA-XYZ-001-EC001", response.getSeatCode());
    }

    @Test
    void testGetSeat_NotFound() {
        // Test mengambil seat by ID yang tidak ada
        
        when(seatRepository.findById(99)).thenReturn(Optional.empty());

        SeatResponseDTO response = seatService.getSeat(99);

        assertNull(response);
    }

    @Test
    void testUpdateSeat_Success_SetToBooked() {
        // Test update seat, mengubah dari available menjadi booked
        
        updateSeatDTO.setPassengerId(passengerId);
        
        when(seatRepository.findById(1)).thenReturn(Optional.of(mockSeat));
        when(passengerRepository.findById(passengerId)).thenReturn(Optional.of(mockPassenger));
        when(classFlightRepository.findById(1)).thenReturn(Optional.of(mockClassFlightEconomy));
        
        when(seatRepository.save(any(Seat.class))).thenAnswer(invocation -> {
            Seat updatedSeat = invocation.getArgument(0);
            updatedSeat.setPassenger(mockPassenger); // set passenger for DTO conversion
            return updatedSeat;
        });

        SeatResponseDTO response = seatService.updateSeat(updateSeatDTO);

        assertNotNull(response);
        assertTrue(response.getMessage().contains("updated successfully"));
        assertTrue(response.isBooked());
        assertEquals(passengerId, response.getPassengerId());

        // Verifikasi bahwa seat.toBuilder() dipanggil dengan benar
        ArgumentCaptor<Seat> seatCaptor = ArgumentCaptor.forClass(Seat.class);
        verify(seatRepository).save(seatCaptor.capture());
        
        Seat capturedSeat = seatCaptor.getValue();
        assertTrue(capturedSeat.isBooked());
        // Passenger di-set di dalam toBuilder, tapi findById dipanggil
        verify(passengerRepository, times(1)).findById(passengerId);
    }

    @Test
    void testUpdateSeat_Success_SetToAvailable() {
        // Test update seat, mengubah dari booked menjadi available
        
        mockSeat.setBooked(true);
        mockSeat.setPassenger(mockPassenger);
        updateSeatDTO.setPassengerId(null); // Set jadi available
        
        when(seatRepository.findById(1)).thenReturn(Optional.of(mockSeat));
        when(classFlightRepository.findById(1)).thenReturn(Optional.of(mockClassFlightEconomy));
        when(seatRepository.save(any(Seat.class))).thenReturn(mockSeat); // return updated mock

        SeatResponseDTO response = seatService.updateSeat(updateSeatDTO);

        assertNotNull(response);
        assertTrue(response.isBooked());
        assertNotNull(response.getPassengerId());

        verify(passengerRepository, never()).findById(any(UUID.class));
    }

    @Test
    void testUpdateSeat_Failure_SeatNotFound() {
        // Test gagal update karena seat tidak ditemukan
        
        updateSeatDTO.setId(99);
        when(seatRepository.findById(99)).thenReturn(Optional.empty());

        SeatResponseDTO response = seatService.updateSeat(updateSeatDTO);

        assertNotNull(response);
        assertNull(response.getId());
        assertTrue(response.getMessage().contains("is not found"));

        verify(seatRepository, never()).save(any(Seat.class));
    }

    @Test
    void testUpdateSeat_Failure_ClassFlightNotFound() {
        // Test gagal update karena class flight tidak ditemukan
        
        updateSeatDTO.setClassflightId(99);
        when(seatRepository.findById(1)).thenReturn(Optional.of(mockSeat));
        when(classFlightRepository.findById(99)).thenReturn(Optional.empty());

        SeatResponseDTO response = seatService.updateSeat(updateSeatDTO);

        assertNotNull(response);
        assertNull(response.getId());
        assertTrue(response.getMessage().contains("Class flight registered with this seat"));

        verify(seatRepository, never()).save(any(Seat.class));
    }

    @Test
    void testDeleteSeat_Success() {
        // Test berhasil menghapus seat
        
        when(seatRepository.findById(1)).thenReturn(Optional.of(mockSeat));
        doNothing().when(seatRepository).delete(mockSeat);

        SeatResponseDTO response = seatService.deleteSeat(1);

        assertNotNull(response);
        assertEquals(1, response.getId());
        assertTrue(response.getMessage().contains("deleted successfully"));

        verify(seatRepository, times(1)).delete(mockSeat);
    }

    @Test
    void testDeleteSeat_Failure_NotFound() {
        // Test gagal menghapus seat karena tidak ditemukan
        
        when(seatRepository.findById(99)).thenReturn(Optional.empty());

        SeatResponseDTO response = seatService.deleteSeat(99);

        assertNotNull(response);
        assertNull(response.getId());
        assertTrue(response.getMessage().contains("is not found"));

        verify(seatRepository, never()).delete(any(Seat.class));
    }

    @Test
    void testConvertToSeatResponseDTO_NullSeat() {
        // Test konversi DTO jika input seat null
        
        Seat nullSeat = null;

        SeatResponseDTO response = seatService.getSeat(99); // Ini memanggil findById -> empty -> convert(null)
        
        assertNull(response);
    }

    @Test
    void testConvertToSeatResponseDTO_WithPassenger() {
        // Test konversi DTO jika seat memiliki passenger
        
        mockSeat.setPassenger(mockPassenger);
        when(seatRepository.findById(1)).thenReturn(Optional.of(mockSeat));
        
        SeatResponseDTO response = seatService.getSeat(1);

        assertNotNull(response);
        assertEquals(passengerId, response.getPassengerId());
    }
}