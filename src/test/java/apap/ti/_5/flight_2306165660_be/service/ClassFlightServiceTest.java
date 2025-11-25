package apap.ti._5.flight_2306165660_be.service;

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
import apap.ti._5.flight_2306165660_be.service.flight.ClassFlightServiceImplementation;
import apap.ti._5.flight_2306165660_be.service.flight.SeatService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClassFlightServiceTest {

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

    // Data Mocks
    private Flight mockFlight;
    private Airplane mockAirplane;
    private ClassFlight mockClassFlight;
    private AddClassFlightDTO addClassFlightDTO;
    private UpdateClassFlightDTO updateClassFlightDTO;

    @BeforeEach
    void setUp() {
        // Inisialisasi data mock umum untuk setiap tes
        mockAirplane = Airplane.builder()
                .id("GA-XYZ")
                .seatCapacity(200) 
                .build();

        mockFlight = Flight.builder()
                .id("GA-XYZ-001")
                .airplane(mockAirplane)
                .classes(new ArrayList<>()) 
                .build();

        mockClassFlight = ClassFlight.builder()
                .id(1)
                .flight(mockFlight)
                .classType("Economy")
                .seatCapacity(150)
                .availableSeats(100) 
                .price(1000f)
                .build();
        
        mockFlight.getClasses().add(mockClassFlight);

        // DTO untuk create
        addClassFlightDTO = AddClassFlightDTO.builder()
                .flightId("GA-XYZ-001")
                .classType("Business")
                .seatCapacity(30)
                .price(2500f)
                .build();
        
        // DTO untuk update
        updateClassFlightDTO = UpdateClassFlightDTO.builder()
                .id(1)
                .flightId("GA-XYZ-001")
                .classType("Economy")
                .seatCapacity(160)
                .price(1100f)
                .build();
    }

    // --- createClassFlight ---

    @Test
    void testCreateClassFlight_Success() {
        // Menguji pembuatan class flight baru berhasil
        
        when(classFlightRepository.findAll()).thenReturn(Collections.emptyList()); 
        when(flightRepository.findById("GA-XYZ-001")).thenReturn(Optional.of(mockFlight));
        
        when(classFlightRepository.save(any(ClassFlight.class))).thenAnswer(invocation -> {
            ClassFlight cf = invocation.getArgument(0);
            cf.setId(1); // Set ID (karena maxNumber 0 + 1)
            return cf;
        });

        ClassFlightResponseDTO response = classFlightService.createClassFlight(addClassFlightDTO);

        assertNotNull(response);
        assertEquals(1, response.getId());
        assertEquals("Business", response.getClassType());
        assertEquals(30, response.getSeatCapacity());
        assertTrue(response.getMessage().contains("created successfully"));

        verify(seatService, times(30)).createSeat(any(AddSeatDTO.class));
        verify(classFlightRepository, times(1)).save(any(ClassFlight.class));
    }

    @Test
    void testCreateClassFlight_Success_WithExistingMaxId() {
        // Menguji pembuatan class flight berhasil dengan ID yang benar (maxId + 1)
        
        when(classFlightRepository.findAll()).thenReturn(List.of(mockClassFlight)); 
        when(flightRepository.findById("GA-XYZ-001")).thenReturn(Optional.of(mockFlight));
        
        when(classFlightRepository.save(any(ClassFlight.class))).thenAnswer(invocation -> {
            ClassFlight cf = invocation.getArgument(0);
            cf.setId(2);
            return cf;
        });

        ClassFlightResponseDTO response = classFlightService.createClassFlight(addClassFlightDTO);

        assertNotNull(response);
        assertEquals(2, response.getId()); 
        assertEquals("Business", response.getClassType());

        verify(seatService, times(addClassFlightDTO.getSeatCapacity())).createSeat(any(AddSeatDTO.class));
    }

    @Test
    void testCreateClassFlight_Failure_FlightNotFound() {
        // Menguji pembuatan class flight gagal karena Flight tidak ditemukan
        
        when(classFlightRepository.findAll()).thenReturn(Collections.emptyList());
        when(flightRepository.findById("GA-XYZ-001")).thenReturn(Optional.empty());

        ClassFlightResponseDTO response = classFlightService.createClassFlight(addClassFlightDTO);

        assertNotNull(response);
        assertNull(response.getId());
        assertTrue(response.getMessage().contains("is not found"));

        verify(classFlightRepository, never()).save(any(ClassFlight.class));
        verify(seatService, never()).createSeat(any(AddSeatDTO.class));
    }

    // --- getAllClassFlights ---

    @Test
    void testGetAllClassFlights_Success() {
        // Menguji pengambilan semua class flight berhasil
        
        ClassFlight cf2 = ClassFlight.builder().id(2).classType("First").seatCapacity(10).availableSeats(10).price(5000f).build();
        when(classFlightRepository.findAll()).thenReturn(List.of(mockClassFlight, cf2));

        List<ClassFlightResponseDTO> responses = classFlightService.getAllClassFlights();

        assertNotNull(responses);
        assertEquals(2, responses.size());
        assertEquals("Economy", responses.get(0).getClassType());
        assertEquals("First", responses.get(1).getClassType());
    }

    @Test
    void testGetAllClassFlights_Success_EmptyList() {
        // Menguji pengambilan class flight ketika daftar kosong
        
        when(classFlightRepository.findAll()).thenReturn(Collections.emptyList());

        List<ClassFlightResponseDTO> responses = classFlightService.getAllClassFlights();

        assertNotNull(responses);
        assertTrue(responses.isEmpty());
    }

    // --- getClassFlight ---

    @Test
    void testGetClassFlight_Success_Found() {
        // Menguji pengambilan satu class flight by ID berhasil
        
        when(classFlightRepository.findById(1)).thenReturn(Optional.of(mockClassFlight));

        ClassFlightResponseDTO response = classFlightService.getClassFlight(1);

        assertNotNull(response);
        assertEquals(1, response.getId());
        assertEquals("Economy", response.getClassType());
    }

    @Test
    void testGetClassFlight_Failure_NotFound() {
        // Menguji pengambilan class flight by ID gagal (tidak ditemukan)
        
        when(classFlightRepository.findById(99)).thenReturn(Optional.empty());

        ClassFlightResponseDTO response = classFlightService.getClassFlight(99);

        assertNull(response);
    }

    // --- updateClassFlight ---

    @Test
    void testUpdateClassFlight_Failure_ClassFlightNotFound() {
        // Menguji update gagal karena ClassFlight target tidak ditemukan
        
        when(classFlightRepository.findById(1)).thenReturn(Optional.empty());

        ClassFlightResponseDTO response = classFlightService.updateClassFlight(updateClassFlightDTO);

        assertNotNull(response);
        assertNull(response.getId());
        assertTrue(response.getMessage().contains("not found"));
        verify(classFlightRepository, never()).save(any(ClassFlight.class));
    }

    @Test
    void testUpdateClassFlight_Failure_FlightNotFound() {
        // Menguji update gagal karena Flight terkait tidak ditemukan
        
        when(classFlightRepository.findById(1)).thenReturn(Optional.of(mockClassFlight));
        when(flightRepository.findById("GA-XYZ-001")).thenReturn(Optional.empty());

        ClassFlightResponseDTO response = classFlightService.updateClassFlight(updateClassFlightDTO);

        assertNotNull(response);
        assertNull(response.getId());
        assertTrue(response.getMessage().contains("Flight registered with this class"));
        verify(classFlightRepository, never()).save(any(ClassFlight.class));
    }

    @Test
    void testUpdateClassFlight_Failure_CapacityLessThanBooked() {
        // Menguji update gagal karena kapasitas baru lebih kecil dari jumlah kursi terisi
        // Setup: capacity 150, available 100 -> 50 terisi (bookedOld)
        
        updateClassFlightDTO.setSeatCapacity(40); // Kapasitas baru (40) < terisi (50)
        when(classFlightRepository.findById(1)).thenReturn(Optional.of(mockClassFlight));
        when(flightRepository.findById("GA-XYZ-001")).thenReturn(Optional.of(mockFlight));

        ClassFlightResponseDTO response = classFlightService.updateClassFlight(updateClassFlightDTO);

        assertNotNull(response);
        assertNull(response.getId());
        assertTrue(response.getMessage().contains("not enough for booked seat"));
        verify(classFlightRepository, never()).save(any(ClassFlight.class));
    }

    @Test
    void testUpdateClassFlight_Failure_ExceedsAirplaneCapacity() {
        // Menguji update gagal karena total kapasitas class melebihi kapasitas pesawat
        // Setup: airplane capacity 200, mockClassFlight capacity 150
        
        ClassFlight cf2 = ClassFlight.builder().id(2).seatCapacity(45).build(); // Total awal = 150 + 45 = 195
        mockFlight.getClasses().add(cf2);

        updateClassFlightDTO.setSeatCapacity(160); // Kapasitas baru 160 (diff +10)
        // Total baru = 195 (total lama) + 10 (diff) = 205
        // 205 > 200 (kapasitas pesawat) -> Harusnya gagal
        
        when(classFlightRepository.findById(1)).thenReturn(Optional.of(mockClassFlight));
        when(flightRepository.findById("GA-XYZ-001")).thenReturn(Optional.of(mockFlight));
        
        ClassFlightResponseDTO response = classFlightService.updateClassFlight(updateClassFlightDTO);

        assertNotNull(response);
        assertNull(response.getId());
        assertTrue(response.getMessage().contains("exceeded airplane seat"));
        verify(classFlightRepository, never()).save(any(ClassFlight.class));
    }

    @Test
    void testUpdateClassFlight_Success_IncreaseCapacity() {
        // Menguji update berhasil (menambah kapasitas)
        // Setup: airplane capacity 200, mockClassFlight 150
        
        updateClassFlightDTO.setSeatCapacity(160); // Kapasitas baru 160 (diff +10)
        // Total baru = 150 (total lama) + 10 (diff) = 160
        // 160 <= 200 (kapasitas pesawat) -> Harusnya berhasil
        
        when(classFlightRepository.findById(1)).thenReturn(Optional.of(mockClassFlight));
        when(flightRepository.findById("GA-XYZ-001")).thenReturn(Optional.of(mockFlight));
        when(classFlightRepository.save(any(ClassFlight.class))).thenReturn(mockClassFlight);

        ClassFlightResponseDTO response = classFlightService.updateClassFlight(updateClassFlightDTO);

        assertNotNull(response);
        assertEquals(1, response.getId());
        assertTrue(response.getMessage().contains("updated successfully"));
        
        verify(seatService, times(10)).createSeat(any(AddSeatDTO.class));
        verify(seatRepository, never()).delete(any(Seat.class));
        verify(classFlightRepository, times(1)).save(any(ClassFlight.class));
    }

    @Test
    void testUpdateClassFlight_Success_DecreaseCapacity_NoConflict() {
        // Menguji update berhasil (mengurangi kapasitas) tanpa konflik kursi terisi
        
        mockClassFlight.setAvailableSeats(150); // Semua 150 kursi tersedia (0 terisi)
        updateClassFlightDTO.setSeatCapacity(140); // Kapasitas baru 140 (diff -10)
        
        // Buat 150 mock seats (semua available)
        List<Seat> mockSeats = new ArrayList<>();
        for (int i = 0; i < 150; i++) {
            mockSeats.add(Seat.builder().id(i).isBooked(false).build());
        }

        when(classFlightRepository.findById(1)).thenReturn(Optional.of(mockClassFlight));
        when(flightRepository.findById("GA-XYZ-001")).thenReturn(Optional.of(mockFlight));
        when(seatRepository.findByClassFlight_Id(1)).thenReturn(mockSeats);
        when(classFlightRepository.save(any(ClassFlight.class))).thenReturn(mockClassFlight);

        ClassFlightResponseDTO response = classFlightService.updateClassFlight(updateClassFlightDTO);

        assertNotNull(response);
        assertEquals(1, response.getId());
        assertTrue(response.getMessage().contains("updated successfully"));

        // Verifikasi 10 kursi dihapus
        verify(seatService, never()).createSeat(any(AddSeatDTO.class));
        verify(seatRepository, times(10)).delete(any(Seat.class));
        verify(classFlightRepository, times(1)).save(any(ClassFlight.class));
    }

    @Test
    void testUpdateClassFlight_Failure_DecreaseCapacity_BookedConflict() {
        // Menguji update gagal (mengurangi kapasitas) karena kursi yang akan dihapus terisi
        
        updateClassFlightDTO.setSeatCapacity(140); // Kapasitas baru 140 (diff -10, hapus 10)
        
        // Buat 150 mock seats
        List<Seat> mockSeats = new ArrayList<>();
        for (int i = 0; i < 149; i++) {
            mockSeats.add(Seat.builder().id(i).isBooked(false).build());
        }
        // Kursi terakhir (yang akan dihapus) terisi
        mockSeats.add(Seat.builder().id(149).isBooked(true).build());

        when(classFlightRepository.findById(1)).thenReturn(Optional.of(mockClassFlight));
        when(flightRepository.findById("GA-XYZ-001")).thenReturn(Optional.of(mockFlight));
        when(seatRepository.findByClassFlight_Id(1)).thenReturn(mockSeats);

        ClassFlightResponseDTO response = classFlightService.updateClassFlight(updateClassFlightDTO);

        assertNotNull(response);
        assertNull(response.getId());
        assertTrue(response.getMessage().contains("booked seat that needs to be deleted"));
        
        // Verifikasi tidak ada kursi yang dihapus atau disimpan
        verify(seatRepository, never()).delete(any(Seat.class));
        verify(classFlightRepository, never()).save(any(ClassFlight.class));
    }
    
    @Test
    void testUpdateClassFlight_DecreaseCapacity_NotEnoughSeatsToDelete() {
        // Menguji pengurangan kapasitas ketika jumlah kursi di repo < jumlah yg ingin dihapus
        // (Misal: kapasitas 150 -> 140, tapi di repo cuma ada 5 kursi)
        // Logika `if (toBeDeletedQty > 0 && allSeats.size() >= toBeDeletedQty)`
        
        updateClassFlightDTO.setSeatCapacity(140); // Kapasitas baru 140 (diff -10, hapus 10)
        
        List<Seat> mockSeats = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            mockSeats.add(Seat.builder().id(i).isBooked(false).build());
        }

        when(classFlightRepository.findById(1)).thenReturn(Optional.of(mockClassFlight));
        when(flightRepository.findById("GA-XYZ-001")).thenReturn(Optional.of(mockFlight));
        when(seatRepository.findByClassFlight_Id(1)).thenReturn(mockSeats);
        when(classFlightRepository.save(any(ClassFlight.class))).thenReturn(mockClassFlight);

        ClassFlightResponseDTO response = classFlightService.updateClassFlight(updateClassFlightDTO);

        assertNotNull(response);
        assertTrue(response.getMessage().contains("updated successfully"));

        verify(seatRepository, never()).delete(any(Seat.class));
        verify(classFlightRepository, times(1)).save(any(ClassFlight.class));
    }


    // --- deleteClassFlight ---

    @Test
    void testDeleteClassFlight_Success() {
        // Menguji penghapusan class flight berhasil
        
        when(classFlightRepository.findById(1)).thenReturn(Optional.of(mockClassFlight));
        doNothing().when(classFlightRepository).delete(mockClassFlight);

        ClassFlightResponseDTO response = classFlightService.deleteClassFlight(1);

        assertNotNull(response);
        assertEquals(1, response.getId());
        assertTrue(response.getMessage().contains("deleted successfully"));
        
        verify(classFlightRepository, times(1)).delete(mockClassFlight);
    }

    @Test
    void testDeleteClassFlight_Failure_NotFound() {
        // Menguji penghapusan gagal (tidak ditemukan)
        
        when(classFlightRepository.findById(99)).thenReturn(Optional.empty());

        ClassFlightResponseDTO response = classFlightService.deleteClassFlight(99);

        assertNotNull(response);
        assertNull(response.getId());
        assertTrue(response.getMessage().contains("not found"));

        verify(classFlightRepository, never()).delete(any(ClassFlight.class));
    }

    // --- convertToClassFlightResponseDTO ---

    @Test
    void testConvertToClassFlightResponseDTO_Success() {
        // Menguji konversi model ke DTO (public method)
        
        ClassFlightResponseDTO response = classFlightService.convertToClassFlightResponseDTO(mockClassFlight);

        assertNotNull(response);
        assertEquals(mockClassFlight.getId(), response.getId());
        assertEquals(mockClassFlight.getClassType(), response.getClassType());
        assertEquals(mockClassFlight.getSeatCapacity(), response.getSeatCapacity());
        assertEquals(mockClassFlight.getAvailableSeats(), response.getAvailableSeats());
        assertEquals(mockClassFlight.getPrice(), response.getPrice());
        assertEquals("", response.getMessage());
    }

    @Test
    void testConvertToClassFlightResponseDTO_NullInput() {
        // Menguji konversi model ke DTO ketika input null
        
        ClassFlightResponseDTO response = classFlightService.convertToClassFlightResponseDTO(null);

        assertNull(response);
    }
}