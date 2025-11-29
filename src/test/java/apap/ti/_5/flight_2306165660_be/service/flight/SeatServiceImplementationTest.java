package apap.ti._5.flight_2306165660_be.service.flight;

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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class SeatServiceImplementationTest {

    @Mock
    private SeatRepository seatRepository;

    @Mock
    private PassengerRepository passengerRepository;

    @Mock
    private ClassFlightRepository classFlightRepository;

    @InjectMocks
    private SeatServiceImplementation seatService;

    private Flight flight;
    private ClassFlight classFlightEconomy;
    private ClassFlight classFlightBusiness;
    private ClassFlight classFlightFirst;
    private Passenger passenger;
    private Seat seat;
    private AddSeatDTO addSeatDTO;
    private UpdateSeatDTO updateSeatDTO;

    @BeforeEach
    void setUp() {
        flight = Flight.builder()
                .id("FL-001")
                .build();

        classFlightEconomy = ClassFlight.builder()
                .id(101)
                .flight(flight)
                .classType("Economy")
                .build();

        classFlightBusiness = ClassFlight.builder()
                .id(102)
                .flight(flight)
                .classType("Business")
                .build();

        classFlightFirst = ClassFlight.builder()
                .id(103)
                .flight(flight)
                .classType("First")
                .build();

        passenger = Passenger.builder()
                .id(UUID.randomUUID())
                .fullName("John Doe")
                .build();

        seat = Seat.builder()
                .id(1)
                .seatCode("FL-001-EC001")
                .classFlight(classFlightEconomy)
                .isBooked(false)
                .build();

        addSeatDTO = AddSeatDTO.builder()
                .classflightId(101)
                .passengerId(passenger.getId())
                .build();

        updateSeatDTO = UpdateSeatDTO.builder()
                .id(1)
                .classflightId(101)
                .passengerId(passenger.getId())
                .build();
    }

    // ========================== CREATE SEAT ==========================

    @Test
    void testCreateSeat_ClassFlightNotFound() {
        when(classFlightRepository.findById(101)).thenReturn(Optional.empty());
        // Mock findAll untuk maxNumber logic
        when(seatRepository.findAll()).thenReturn(new ArrayList<>());

        SeatResponseDTO response = seatService.createSeat(addSeatDTO);

        assertTrue(response.getMessage().contains("Class flight registered with this seat (101) not found"));
        verify(seatRepository, never()).save(any());
    }

    @Test
    void testCreateSeat_Success_Economy_WithPassenger() {
        // Arrange
        // Mock Global ID Max
        Seat existingSeat = Seat.builder().id(5).build();
        when(seatRepository.findAll()).thenReturn(List.of(existingSeat));

        when(classFlightRepository.findById(101)).thenReturn(Optional.of(classFlightEconomy));
        when(passengerRepository.findById(passenger.getId())).thenReturn(Optional.of(passenger));

        // Mock Class Specific ID Max (misal sudah ada EC002)
        Seat seatEc = Seat.builder().seatCode("FL-001-EC002").build();
        when(seatRepository.findBySeatCodeStartingWithAndClassFlight_Flight_Id("FL-001-EC", "FL-001"))
                .thenReturn(List.of(seatEc));

        when(seatRepository.save(any(Seat.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        SeatResponseDTO response = seatService.createSeat(addSeatDTO);

        // Assert
        assertNotNull(response);
        assertEquals(6, response.getId()); // 5 + 1
        assertEquals("FL-001-EC003", response.getSeatCode()); // 002 + 1
        assertTrue(response.isBooked());
        assertEquals(passenger.getId(), response.getPassengerId());
        assertTrue(response.getMessage().contains("created successfully"));
    }

    @Test
    void testCreateSeat_Success_Business_NoPassenger() {
        // Arrange
        addSeatDTO.setPassengerId(null);
        addSeatDTO.setClassflightId(102);

        when(seatRepository.findAll()).thenReturn(new ArrayList<>()); // Max ID 0
        when(classFlightRepository.findById(102)).thenReturn(Optional.of(classFlightBusiness));
        
        // No existing business seats
        when(seatRepository.findBySeatCodeStartingWithAndClassFlight_Flight_Id("FL-001-BU", "FL-001"))
                .thenReturn(new ArrayList<>());

        when(seatRepository.save(any(Seat.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        SeatResponseDTO response = seatService.createSeat(addSeatDTO);

        // Assert
        assertEquals(1, response.getId());
        assertEquals("FL-001-BU001", response.getSeatCode());
        assertFalse(response.isBooked());
        assertNull(response.getPassengerId());
    }

    @Test
    void testCreateSeat_Success_First() {
        // Arrange
        addSeatDTO.setClassflightId(103);
        addSeatDTO.setPassengerId(null);

        when(seatRepository.findAll()).thenReturn(new ArrayList<>());
        when(classFlightRepository.findById(103)).thenReturn(Optional.of(classFlightFirst));
        when(seatRepository.findBySeatCodeStartingWithAndClassFlight_Flight_Id("FL-001-FI", "FL-001"))
                .thenReturn(new ArrayList<>());
        when(seatRepository.save(any(Seat.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        SeatResponseDTO response = seatService.createSeat(addSeatDTO);

        // Assert
        assertEquals("FL-001-FI001", response.getSeatCode());
    }

    // ========================== GET SEATS ==========================

    @Test
    void testGetSeatsAtFlight_All() {
        // Arrange
        List<Seat> seats = new ArrayList<>();
        seats.add(Seat.builder().id(1).isBooked(true).classFlight(classFlightEconomy).build());
        seats.add(Seat.builder().id(2).isBooked(false).classFlight(classFlightEconomy).build());

        when(seatRepository.findByClassFlight_Flight_Id("FL-001")).thenReturn(seats);

        // Act
        List<SeatResponseDTO> result = seatService.getSeatsAtFlight("FL-001", "false");

        // Assert
        assertEquals(2, result.size());
    }

    @Test
    void testGetSeatsAtFlight_ActiveOnly() {
        // Arrange
        List<Seat> seats = new ArrayList<>();
        seats.add(Seat.builder().id(1).isBooked(true).classFlight(classFlightEconomy).build());
        seats.add(Seat.builder().id(2).isBooked(false).classFlight(classFlightEconomy).build());

        when(seatRepository.findByClassFlight_Flight_Id("FL-001")).thenReturn(seats);

        // Act
        List<SeatResponseDTO> result = seatService.getSeatsAtFlight("FL-001", "true");

        // Assert
        assertEquals(1, result.size());
        assertEquals(2, result.get(0).getId()); // Hanya ID 2 yang tidak booked
        assertFalse(result.get(0).isBooked());
    }

    // ========================== GET SEAT BY ID ==========================

    @Test
    void testGetSeat_Found() {
        when(seatRepository.findById(1)).thenReturn(Optional.of(seat));

        SeatResponseDTO response = seatService.getSeat(1);

        assertNotNull(response);
        assertEquals(1, response.getId());
    }

    @Test
    void testGetSeat_NotFound() {
        when(seatRepository.findById(99)).thenReturn(Optional.empty());

        SeatResponseDTO response = seatService.getSeat(99);

        assertNull(response);
    }

    // ========================== UPDATE SEAT ==========================

    @Test
    void testUpdateSeat_SeatNotFound() {
        when(seatRepository.findById(1)).thenReturn(Optional.empty());

        SeatResponseDTO response = seatService.updateSeat(updateSeatDTO);

        assertTrue(response.getMessage().contains("Seat with id 1 is not found"));
        verify(seatRepository, never()).save(any());
    }

    @Test
    void testUpdateSeat_ClassFlightNotFound() {
        when(seatRepository.findById(1)).thenReturn(Optional.of(seat));
        when(classFlightRepository.findById(101)).thenReturn(Optional.empty());

        SeatResponseDTO response = seatService.updateSeat(updateSeatDTO);

        assertTrue(response.getMessage().contains("Class flight registered with this seat (101) not found"));
    }

    @Test
    void testUpdateSeat_Success_AddPassenger() {
        when(seatRepository.findById(1)).thenReturn(Optional.of(seat)); // Existing seat not booked
        when(classFlightRepository.findById(101)).thenReturn(Optional.of(classFlightEconomy));
        when(passengerRepository.findById(passenger.getId())).thenReturn(Optional.of(passenger));
        when(seatRepository.save(any(Seat.class))).thenAnswer(i -> i.getArgument(0));

        SeatResponseDTO response = seatService.updateSeat(updateSeatDTO);

        assertNotNull(response);
        assertTrue(response.isBooked());
        assertEquals(passenger.getId(), response.getPassengerId());
        assertTrue(response.getMessage().contains("updated successfully"));
    }

    @Test
    void testUpdateSeat_Success_RemovePassenger() {
        updateSeatDTO.setPassengerId(null);
        seat.setBooked(true);
        seat.setPassenger(passenger);

        when(seatRepository.findById(1)).thenReturn(Optional.of(seat));
        when(classFlightRepository.findById(101)).thenReturn(Optional.of(classFlightEconomy));
        when(seatRepository.save(any(Seat.class))).thenAnswer(i -> i.getArgument(0));

        SeatResponseDTO response = seatService.updateSeat(updateSeatDTO);

        assertNotNull(response);
        assertFalse(response.isBooked());
        assertNull(response.getPassengerId());
    }

    // ========================== DELETE SEAT ==========================

    @Test
    void testDeleteSeat_NotFound() {
        when(seatRepository.findById(1)).thenReturn(Optional.empty());

        SeatResponseDTO response = seatService.deleteSeat(1);

        assertTrue(response.getMessage().contains("Seat with id 1 is not found"));
    }

    @Test
    void testDeleteSeat_AlreadyBooked() {
        seat.setPassenger(passenger);
        when(seatRepository.findById(1)).thenReturn(Optional.of(seat));

        SeatResponseDTO response = seatService.deleteSeat(1);

        assertTrue(response.getMessage().contains("already booked"));
        verify(seatRepository, never()).delete(any());
    }

    @Test
    void testDeleteSeat_Success() {
        seat.setPassenger(null);
        when(seatRepository.findById(1)).thenReturn(Optional.of(seat));

        SeatResponseDTO response = seatService.deleteSeat(1);

        assertTrue(response.getMessage().contains("deleted successfully"));
        verify(seatRepository, times(1)).delete(seat);
    }
}