package apap.ti._5.flight_2306165660_be.service;

import apap.ti._5.flight_2306165660_be.dto.flight.request.passenger.AddPassangerDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.request.passenger.UpdatePassengerDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.response.PassengerResponseDTO;
import apap.ti._5.flight_2306165660_be.model.flight.Passenger;
import apap.ti._5.flight_2306165660_be.model.flight.Seat;
import apap.ti._5.flight_2306165660_be.repository.flight.PassengerRepository;
import apap.ti._5.flight_2306165660_be.service.flight.PassengerServiceImplementation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class PassengerServiceTest {

    @Mock
    private PassengerRepository passengerRepository;

    @InjectMocks
    private PassengerServiceImplementation passengerService;

    private AddPassangerDTO addPassangerDTO;
    private UpdatePassengerDTO updatePassengerDTO;
    private Passenger passenger;
    private UUID passengerId;

    @BeforeEach
    void setUp() {
        // Inisialisasi data dummy
        passengerId = UUID.randomUUID();

        addPassangerDTO = AddPassangerDTO.builder()
                .fullName("John Doe")
                .birthDate(new Date())
                .gender(1)
                .idPassport("P12345")
                .build();

        updatePassengerDTO = UpdatePassengerDTO.builder()
                .id(passengerId)
                .fullName("John Doe Updated")
                .birthDate(new Date())
                .gender(1)
                .idPassport("P54321")
                .build();

        passenger = Passenger.builder()
                .id(passengerId)
                .fullName("John Doe")
                .birthDate(new Date())
                .gender(1)
                .idPassport("P12345")
                .seatList(new ArrayList<>()) // Inisialisasi list untuk menghindari NullPointerException
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    @Test
    void createPassenger_Success() {
        // Menguji pembuatan passenger sukses
        
        ArgumentCaptor<Passenger> passengerCaptor = ArgumentCaptor.forClass(Passenger.class);
        
        when(passengerRepository.save(passengerCaptor.capture())).thenAnswer(invocation -> {
            Passenger p = invocation.getArgument(0);
            p.setId(passengerId); 
            return p;
        });

        PassengerResponseDTO response = passengerService.createPassenger(addPassangerDTO);

        Passenger savedPassenger = passengerCaptor.getValue();
        
        assertNotNull(response);
        assertNotNull(savedPassenger.getId()); // ID di-generate oleh builder
        assertEquals(addPassangerDTO.getFullName(), savedPassenger.getFullName());
        assertEquals(addPassangerDTO.getIdPassport(), savedPassenger.getIdPassport());
        
        assertEquals(passengerId, response.getId());
        assertEquals(addPassangerDTO.getFullName(), response.getFullName());
        assertTrue(response.getMessage().contains("created successfully."));
        verify(passengerRepository, times(1)).save(any(Passenger.class));
    }

    @Test
    void getAllPassengers_Success() {
        // Menguji pengambilan semua passenger
        Passenger passenger2 = Passenger.builder()
                .id(UUID.randomUUID())
                .fullName("Jane Doe")
                .seatList(new ArrayList<>())
                .build();
        
        when(passengerRepository.findAll()).thenReturn(List.of(passenger, passenger2));

        List<PassengerResponseDTO> responses = passengerService.getAllPassengers();

        assertNotNull(responses);
        assertEquals(2, responses.size());
        assertEquals(passenger.getId(), responses.get(0).getId());
        assertEquals(passenger2.getId(), responses.get(1).getId());
    }

    @Test
    void getAllPassengers_Empty() {
        // Menguji jika tidak ada passenger
        when(passengerRepository.findAll()).thenReturn(Collections.emptyList());

        List<PassengerResponseDTO> responses = passengerService.getAllPassengers();

        assertNotNull(responses);
        assertTrue(responses.isEmpty());
    }

    @Test
    void getPassenger_Success() {
        // Menguji pengambilan passenger by ID jika ditemukan
        when(passengerRepository.findById(passengerId)).thenReturn(Optional.of(passenger));

        PassengerResponseDTO response = passengerService.getPassenger(passengerId);

        assertNotNull(response);
        assertEquals(passengerId, response.getId());
        assertEquals(passenger.getFullName(), response.getFullName());
        assertTrue(response.getMessage().isEmpty()); // Pesan kosong jika sukses get
    }

    @Test
    void getPassenger_NotFound() {
        // Menguji jika passenger by ID tidak ditemukan
        when(passengerRepository.findById(passengerId)).thenReturn(Optional.empty());

        PassengerResponseDTO response = passengerService.getPassenger(passengerId);

        assertNotNull(response);
        assertNull(response.getId()); // ID akan null
        assertTrue(response.getMessage().contains("not found."));
    }

    @Test
    void updatePassenger_Success() {
        // Menguji update passenger jika ditemukan
        
        when(passengerRepository.findById(updatePassengerDTO.getId())).thenReturn(Optional.of(passenger));

        ArgumentCaptor<Passenger> passengerCaptor = ArgumentCaptor.forClass(Passenger.class);
        
        when(passengerRepository.save(passengerCaptor.capture())).thenAnswer(invocation -> invocation.getArgument(0));

        PassengerResponseDTO response = passengerService.updatePassenger(updatePassengerDTO);

        Passenger savedPassenger = passengerCaptor.getValue();

        assertNotNull(response);
        assertNotEquals(passengerId, savedPassenger.getId());
        assertEquals(updatePassengerDTO.getFullName(), savedPassenger.getFullName());
        assertEquals(updatePassengerDTO.getIdPassport(), savedPassenger.getIdPassport());

        assertEquals(savedPassenger.getId(), response.getId());
        assertEquals(updatePassengerDTO.getFullName(), response.getFullName());
        assertTrue(response.getMessage().contains("updated successfully."));
        verify(passengerRepository, times(1)).save(any(Passenger.class));
    }

    @Test
    void updatePassenger_NotFound() {
        // Menguji update jika passenger tidak ditemukan
        when(passengerRepository.findById(updatePassengerDTO.getId())).thenReturn(Optional.empty());

        PassengerResponseDTO response = passengerService.updatePassenger(updatePassengerDTO);

        assertNotNull(response);
        assertNull(response.getId());
        assertTrue(response.getMessage().contains("is not found."));
        verify(passengerRepository, never()).save(any());
    }

    @Test
    void deletePassenger_Success() {
        // Menguji delete passenger jika ditemukan
        when(passengerRepository.findById(passengerId)).thenReturn(Optional.of(passenger));
        
        // doNothing() karena method delete return-nya void
        doNothing().when(passengerRepository).delete(passenger);

        PassengerResponseDTO response = passengerService.deletePassenger(passengerId);

        assertNotNull(response);
        assertEquals(passengerId, response.getId()); // Response DTO dibuat dari passenger sebelum didelete
        assertTrue(response.getMessage().contains("deleted successfully."));
        
        verify(passengerRepository, times(1)).delete(passenger);
    }

    @Test
    void deletePassenger_NotFound() {
        // Menguji delete jika passenger tidak ditemukan
        when(passengerRepository.findById(passengerId)).thenReturn(Optional.empty());

        PassengerResponseDTO response = passengerService.deletePassenger(passengerId);

        assertNotNull(response);
        assertNull(response.getId());
        assertTrue(response.getMessage().contains("is not found."));
        
        verify(passengerRepository, never()).delete(any());
    }

    @Test
    void convertToPassengerResponseDTO_Success_WithSeats() {
        // Menguji konversi DTO dengan data seat
        Seat seat1 = Seat.builder().id(1).seatCode("A1").build();
        Seat seat2 = Seat.builder().id(2).seatCode("B2").build();
        passenger.setSeatList(List.of(seat1, seat2));
        
        String message = "Test Message";
        PassengerResponseDTO response = passengerService.convertToPassengerResponseDTO(passenger, message);

        assertNotNull(response);
        assertEquals(passengerId, response.getId());
        assertEquals(passenger.getFullName(), response.getFullName());
        assertEquals(message, response.getMessage());
        assertEquals(2, response.getListSeatId().size());
        assertEquals(2, response.getListSeatCode().size());
        assertTrue(response.getListSeatId().contains(1));
        assertTrue(response.getListSeatCode().contains("B2"));
    }

    @Test
    void convertToPassengerResponseDTO_Success_NoSeats() {
        // Menguji konversi DTO jika list seat kosong
        passenger.setSeatList(new ArrayList<>()); // Pastikan list kosong, bukan null
        
        PassengerResponseDTO response = passengerService.convertToPassengerResponseDTO(passenger, "");

        assertNotNull(response);
        assertEquals(passengerId, response.getId());
        assertNotNull(response.getListSeatId());
        assertTrue(response.getListSeatId().isEmpty());
        assertNotNull(response.getListSeatCode());
        assertTrue(response.getListSeatCode().isEmpty());
    }

    @Test
    void convertToPassengerResponseDTO_NullPassenger() {
        // Menguji jika passenger yang di-pass null
        PassengerResponseDTO response = passengerService.convertToPassengerResponseDTO(null, "Test");

        assertNull(response);
    }
}