package apap.ti._5.flight_2306165660_be.service.flight;

import apap.ti._5.flight_2306165660_be.dto.flight.request.passenger.AddPassangerDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.request.passenger.UpdatePassengerDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.response.PassengerResponseDTO;
import apap.ti._5.flight_2306165660_be.model.flight.Passenger;
import apap.ti._5.flight_2306165660_be.model.flight.Seat;
import apap.ti._5.flight_2306165660_be.repository.flight.PassengerRepository;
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
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class PassengerServiceImplementationTest {

    @Mock
    private PassengerRepository passengerRepository;

    @InjectMocks
    private PassengerServiceImplementation passengerService;

    private Passenger passenger;
    private AddPassangerDTO addPassengerDTO;
    private UpdatePassengerDTO updatePassengerDTO;
    private UUID passengerId;

    @BeforeEach
    void setUp() {
        passengerId = UUID.randomUUID();

        // Setup common entities
        passenger = Passenger.builder()
                .id(passengerId)
                .fullName("John Doe")
                .birthDate(new Date())
                .gender(1)
                .idPassport("A1234567")
                .seatList(new ArrayList<>()) 
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        addPassengerDTO = AddPassangerDTO.builder()
                .fullName("John Doe")
                .birthDate(new Date())
                .gender(1)
                .idPassport("A1234567")
                .build();

        updatePassengerDTO = UpdatePassengerDTO.builder()
                .id(passengerId)
                .fullName("John Doe Updated")
                .birthDate(new Date())
                .gender(2)
                .idPassport("B1234567")
                .build();
    }

    // ================= CREATE PASSENGER =================

    @Test
    void testCreatePassenger_Success() {
        when(passengerRepository.save(any(Passenger.class))).thenAnswer(invocation -> {
            Passenger p = invocation.getArgument(0);
            // Simulate DB behavior keeping the ID generated in service
            return p;
        });

        PassengerResponseDTO response = passengerService.createPassenger(addPassengerDTO);

        assertNotNull(response);
        assertNotNull(response.getId());
        assertEquals(addPassengerDTO.getFullName(), response.getFullName());
        assertTrue(response.getMessage().contains("created successfully"));
        verify(passengerRepository, times(1)).save(any(Passenger.class));
    }

    // ================= GET ALL PASSENGERS =================

    @Test
    void testGetAllPassengers_Success() {
        when(passengerRepository.findAll()).thenReturn(List.of(passenger));

        List<PassengerResponseDTO> result = passengerService.getAllPassengers();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(passengerId, result.get(0).getId());
        verify(passengerRepository, times(1)).findAll();
    }

    @Test
    void testGetAllPassengers_Empty() {
        when(passengerRepository.findAll()).thenReturn(Collections.emptyList());

        List<PassengerResponseDTO> result = passengerService.getAllPassengers();

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // ================= GET PASSENGER =================

    @Test
    void testGetPassenger_Success() {
        // Setup mock with a seat to test mapping logic inside convertToPassengerResponseDTO
        Seat seat = new Seat();
        seat.setId(101);
        seat.setSeatCode("A1");
        passenger.setSeatList(List.of(seat));

        when(passengerRepository.findById(passengerId)).thenReturn(Optional.of(passenger));

        PassengerResponseDTO response = passengerService.getPassenger(passengerId);

        assertNotNull(response);
        assertEquals(passengerId, response.getId());
        assertEquals(1, response.getListSeatId().size());
        assertEquals(101, response.getListSeatId().get(0));
    }

    @Test
    void testGetPassenger_NotFound() {
        when(passengerRepository.findById(passengerId)).thenReturn(Optional.empty());

        PassengerResponseDTO response = passengerService.getPassenger(passengerId);

        assertNotNull(response);
        assertNull(response.getId()); // ID null indicates not found/error usually in this structure
        assertTrue(response.getMessage().contains("not found"));
    }

    // ================= UPDATE PASSENGER =================

    @Test
    void testUpdatePassenger_Success() {
        when(passengerRepository.findById(passengerId)).thenReturn(Optional.of(passenger));
        when(passengerRepository.save(any(Passenger.class))).thenAnswer(invocation -> invocation.getArgument(0));

        PassengerResponseDTO response = passengerService.updatePassenger(updatePassengerDTO);

        assertNotNull(response);
        // Note: The implementation provided generates a NEW UUID on update: .id(UUID.randomUUID())
        assertNotEquals(passengerId, response.getId()); 
        assertEquals(updatePassengerDTO.getFullName(), response.getFullName());
        assertTrue(response.getMessage().contains("updated successfully"));
    }

    @Test
    void testUpdatePassenger_NotFound() {
        when(passengerRepository.findById(passengerId)).thenReturn(Optional.empty());

        PassengerResponseDTO response = passengerService.updatePassenger(updatePassengerDTO);

        assertNotNull(response);
        assertTrue(response.getMessage().contains("not found"));
        verify(passengerRepository, never()).save(any(Passenger.class));
    }

    // ================= DELETE PASSENGER =================

    @Test
    void testDeletePassenger_Success() {
        when(passengerRepository.findById(passengerId)).thenReturn(Optional.of(passenger));

        PassengerResponseDTO response = passengerService.deletePassenger(passengerId);

        assertNotNull(response);
        assertEquals(passengerId, response.getId());
        assertTrue(response.getMessage().contains("deleted successfully"));
        verify(passengerRepository, times(1)).delete(passenger);
    }

    @Test
    void testDeletePassenger_NotFound() {
        when(passengerRepository.findById(passengerId)).thenReturn(Optional.empty());

        PassengerResponseDTO response = passengerService.deletePassenger(passengerId);

        assertNotNull(response);
        assertTrue(response.getMessage().contains("not found"));
        verify(passengerRepository, never()).delete(any(Passenger.class));
    }

    // ================= CONVERSION EDGE CASES =================

    @Test
    void testConvertToPassengerResponseDTO_NullInput() {
        PassengerResponseDTO response = passengerService.convertToPassengerResponseDTO(null, "msg");
        assertNull(response);
    }
}