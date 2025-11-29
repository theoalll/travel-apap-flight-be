package apap.ti._5.flight_2306165660_be.service.flight;

import apap.ti._5.flight_2306165660_be.dto.flight.request.classFlight.AddClassFlightDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.request.classFlight.UpdateClassFlightDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.request.seat.AddSeatDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.response.ClassFlightResponseDTO;
import apap.ti._5.flight_2306165660_be.model.flight.Airplane;
import apap.ti._5.flight_2306165660_be.model.flight.ClassFlight;
import apap.ti._5.flight_2306165660_be.model.flight.Flight;
import apap.ti._5.flight_2306165660_be.model.flight.Seat;
import apap.ti._5.flight_2306165660_be.repository.flight.ClassFlightRepository;
import apap.ti._5.flight_2306165660_be.repository.flight.FlightRepository;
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

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ClassFlightServiceImplementationTest {

    @Mock
    private ClassFlightRepository classFlightRepository;

    @Mock
    private FlightRepository flightRepository;

    @Mock
    private SeatService seatService;

    @Mock
    private SeatRepository seatRepository;

    @InjectMocks
    private ClassFlightServiceImplementation classFlightService;

    private Flight flight;
    private Airplane airplane;
    private ClassFlight classFlight;
    private AddClassFlightDTO addDTO;
    private UpdateClassFlightDTO updateDTO;

    @BeforeEach
    void setUp() {
        airplane = Airplane.builder()
                .id("AP-001")
                .seatCapacity(100)
                .build();

        flight = Flight.builder()
                .id("FL-001")
                .airplane(airplane)
                .classes(new ArrayList<>())
                .build();

        classFlight = ClassFlight.builder()
                .id(1)
                .flight(flight)
                .classType("Economy")
                .seatCapacity(50)
                .availableSeats(50)
                .price(100000)
                .build();

        // Tambahkan classFlight ke list classes di flight
        flight.getClasses().add(classFlight);

        addDTO = AddClassFlightDTO.builder()
                .flightId("FL-001")
                .classType("Economy")
                .seatCapacity(50)
                .price(100000)
                .build();

        updateDTO = UpdateClassFlightDTO.builder()
                .id(1)
                .flightId("FL-001")
                .classType("Business")
                .seatCapacity(60) // Nambah kapasitas
                .price(200000)
                .build();
    }

    // ========================== CREATE ==========================

    @Test
    void testCreateClassFlight_Success() {
        // Arrange
        when(classFlightRepository.findAll()).thenReturn(new ArrayList<>()); // Empty list -> maxNumber = 0
        when(flightRepository.findById("FL-001")).thenReturn(Optional.of(flight));
        
        // Mock save returning the saved object with ID set
        when(classFlightRepository.save(any(ClassFlight.class))).thenAnswer(invocation -> {
            ClassFlight cf = invocation.getArgument(0);
            return cf;
        });

        // Act
        ClassFlightResponseDTO response = classFlightService.createClassFlight(addDTO);

        // Assert
        assertNotNull(response);
        assertEquals(1, response.getId()); // maxNumber(0) + 1
        assertEquals("Economy", response.getClassType());
        verify(seatService, times(50)).createSeat(any(AddSeatDTO.class)); // Loop create seats
    }

    @Test
    void testCreateClassFlight_FlightNotFound() {
        // Arrange
        when(classFlightRepository.findAll()).thenReturn(new ArrayList<>());
        when(flightRepository.findById("FL-001")).thenReturn(Optional.empty());

        // Act
        ClassFlightResponseDTO response = classFlightService.createClassFlight(addDTO);

        // Assert
        assertNull(response.getId());
        assertTrue(response.getMessage().contains("Flight registered with this class (ID: FL-001) is not found"));
        verify(classFlightRepository, never()).save(any());
    }

    // ========================== GET ALL & GET ONE ==========================

    @Test
    void testGetAllClassFlights() {
        // Arrange
        List<ClassFlight> list = new ArrayList<>();
        list.add(classFlight);
        when(classFlightRepository.findAll()).thenReturn(list);

        // Act
        List<ClassFlightResponseDTO> response = classFlightService.getAllClassFlights();

        // Assert
        assertEquals(1, response.size());
        assertEquals(classFlight.getId(), response.get(0).getId());
    }

    @Test
    void testGetClassFlight() {
        // Arrange
        when(classFlightRepository.findById(1)).thenReturn(Optional.of(classFlight));

        // Act
        ClassFlightResponseDTO response = classFlightService.getClassFlight(1);

        // Assert
        assertNotNull(response);
        assertEquals(1, response.getId());
    }
    
    @Test
    void testGetClassFlight_Null() {
        when(classFlightRepository.findById(99)).thenReturn(Optional.empty());
        assertNull(classFlightService.getClassFlight(99));
    }

    // ========================== UPDATE ==========================

    @Test
    void testUpdateClassFlight_ClassFlightNotFound() {
        // Arrange
        when(classFlightRepository.findById(1)).thenReturn(Optional.empty());

        // Act
        ClassFlightResponseDTO response = classFlightService.updateClassFlight(updateDTO);

        // Assert
        assertTrue(response.getMessage().contains("Class flight with id FL-001 not found"));
    }

    @Test
    void testUpdateClassFlight_FlightNotFound() {
        // Arrange
        when(classFlightRepository.findById(1)).thenReturn(Optional.of(classFlight));
        when(flightRepository.findById("FL-001")).thenReturn(Optional.empty());

        // Act
        ClassFlightResponseDTO response = classFlightService.updateClassFlight(updateDTO);

        // Assert
        assertTrue(response.getMessage().contains("Flight registered with this class (ID: FL-001) is not found"));
    }

    @Test
    void testUpdateClassFlight_NewCapacityLessThanBooked() {
        // Arrange
        // Capacity 50, Available 10 -> Booked 40
        classFlight.setSeatCapacity(50);
        classFlight.setAvailableSeats(10); 
        
        // Update request: Capacity 30 ( < 40 booked)
        updateDTO.setSeatCapacity(30);

        when(classFlightRepository.findById(1)).thenReturn(Optional.of(classFlight));
        when(flightRepository.findById("FL-001")).thenReturn(Optional.of(flight));

        // Act
        ClassFlightResponseDTO response = classFlightService.updateClassFlight(updateDTO);

        // Assert
        assertTrue(response.getMessage().contains("Seat capacity is not enough for booked seat"));
    }

    @Test
    void testUpdateClassFlight_ExceedAirplaneCapacity() {
        // Arrange
        // Airplane capacity 100
        // Existing classFlight: 50
        // New capacity requested: 150 (Diff +100) -> Total 150 > 100
        updateDTO.setSeatCapacity(150);

        when(classFlightRepository.findById(1)).thenReturn(Optional.of(classFlight));
        when(flightRepository.findById("FL-001")).thenReturn(Optional.of(flight));

        // Act
        ClassFlightResponseDTO response = classFlightService.updateClassFlight(updateDTO);

        // Assert
        assertTrue(response.getMessage().contains("Seat capacity is exceeded airplane seat"));
    }

    @Test
    void testUpdateClassFlight_IncreaseCapacity_Success() {
        // Arrange
        // Old: 50, New: 60. Diff +10. Valid within airplane capacity (100)
        updateDTO.setSeatCapacity(60);

        when(classFlightRepository.findById(1)).thenReturn(Optional.of(classFlight));
        when(flightRepository.findById("FL-001")).thenReturn(Optional.of(flight));
        when(classFlightRepository.save(any(ClassFlight.class))).thenAnswer(i -> i.getArgument(0));

        // Act
        ClassFlightResponseDTO response = classFlightService.updateClassFlight(updateDTO);

        // Assert
        assertNotNull(response);
        assertEquals(60, response.getSeatCapacity());
        // Verify 10 new seats created
        verify(seatService, times(10)).createSeat(any(AddSeatDTO.class));
    }

    @Test
    void testUpdateClassFlight_DecreaseCapacity_Success() {
        // Arrange
        // Old: 50, New: 40. Diff -10. 
        updateDTO.setSeatCapacity(40);
        
        List<Seat> seats = new ArrayList<>();
        for (int i = 0; i < 50; i++) {
            seats.add(Seat.builder().id(i).isBooked(false).build());
        }

        when(classFlightRepository.findById(1)).thenReturn(Optional.of(classFlight));
        when(flightRepository.findById("FL-001")).thenReturn(Optional.of(flight));
        when(seatRepository.findByClassFlight_Id(1)).thenReturn(seats);
        when(classFlightRepository.save(any(ClassFlight.class))).thenAnswer(i -> i.getArgument(0));

        // Act
        ClassFlightResponseDTO response = classFlightService.updateClassFlight(updateDTO);

        // Assert
        assertNotNull(response);
        assertEquals(40, response.getSeatCapacity());
        // Verify 10 seats deleted (from index 40 to 49)
        verify(seatRepository, times(10)).delete(any(Seat.class));
    }

    @Test
    void testUpdateClassFlight_DecreaseCapacity_FailIfDeletingBookedSeat() {
        // Arrange
        // Old: 50, New: 40. Diff -10. 
        updateDTO.setSeatCapacity(40);
        
        List<Seat> seats = new ArrayList<>();
        for (int i = 0; i < 50; i++) {
            // Seat terakhir (yang bakal dihapus) statusnya booked
            boolean booked = (i >= 40); 
            seats.add(Seat.builder().id(i).isBooked(booked).build());
        }

        when(classFlightRepository.findById(1)).thenReturn(Optional.of(classFlight));
        when(flightRepository.findById("FL-001")).thenReturn(Optional.of(flight));
        when(seatRepository.findByClassFlight_Id(1)).thenReturn(seats);

        // Act
        ClassFlightResponseDTO response = classFlightService.updateClassFlight(updateDTO);

        // Assert
        assertTrue(response.getMessage().contains("There is booked seat that needs to be deleted"));
        verify(seatRepository, never()).delete(any());
        verify(classFlightRepository, never()).save(any());
    }

    // ========================== DELETE ==========================

    @Test
    void testDeleteClassFlight_Success() {
        // Arrange
        when(classFlightRepository.findById(1)).thenReturn(Optional.of(classFlight));

        // Act
        ClassFlightResponseDTO response = classFlightService.deleteClassFlight(1);

        // Assert
        assertNotNull(response);
        assertTrue(response.getMessage().contains("deleted successfully"));
        verify(classFlightRepository, times(1)).delete(classFlight);
    }

    @Test
    void testDeleteClassFlight_NotFound() {
        // Arrange
        when(classFlightRepository.findById(1)).thenReturn(Optional.empty());

        // Act
        ClassFlightResponseDTO response = classFlightService.deleteClassFlight(1);

        // Assert
        assertTrue(response.getMessage().contains("not found"));
        verify(classFlightRepository, never()).delete(any());
    }
}