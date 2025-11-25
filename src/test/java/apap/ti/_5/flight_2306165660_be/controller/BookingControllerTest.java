package apap.ti._5.flight_2306165660_be.controller;

import apap.ti._5.flight_2306165660_be.controller.flight.BookingController;
import apap.ti._5.flight_2306165660_be.dto.flight.helper.BookingStatisticsDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.request.booking.AddBookingDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.request.booking.UpdateBookingDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.response.BaseResponseDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.response.BookingResponseDTO;
import apap.ti._5.flight_2306165660_be.service.flight.BookingService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingControllerTest {

    @Mock
    private BookingService bookingService;

    @Mock
    private BindingResult bindingResult;

    @InjectMocks
    private BookingController bookingController;

    private AddBookingDTO addBookingDTO;
    private UpdateBookingDTO updateBookingDTO;
    private BookingResponseDTO bookingResponseDTO;
    private BookingStatisticsDTO bookingStatisticsDTO;

    @BeforeEach
    void setUp() {
        // DTO untuk request
        addBookingDTO = AddBookingDTO.builder()
                .flightId("GA-XYZ-001")
                .classFlightId(1)
                .contactEmail("test@example.com")
                .contactPhone("08123456789")
                .passengerCount(1)
                .build();

        updateBookingDTO = UpdateBookingDTO.builder()
                .id("B001")
                .classFlightId(1)
                .contactEmail("test@example.com")
                .contactPhone("0811111111")
                .passengerCount(1)
                .build();

        // DTO untuk response service
        bookingResponseDTO = BookingResponseDTO.builder()
                .id("B001")
                .flightId("GA-XYZ-001")
                .contactEmail("test@example.com")
                .contactPhone("08123456789")
                .status(1)
                .isDeleted(false)
                .createdAt(LocalDateTime.now())
                .build();

        bookingStatisticsDTO = BookingStatisticsDTO.builder()
                .totalBooking(10)
                .totalRevenue(5000000)
                .month("November")
                .build();
    }

    // --- getAllBookings ---

    @Test
    void testGetAllBookings_Success_NoFilter() {
        // Menguji get all bookings, tanpa filter (default filter isDeleted=false)
        BookingResponseDTO b1 = bookingResponseDTO;
        BookingResponseDTO b2 = BookingResponseDTO.builder().id("B002").isDeleted(true).build();
        BookingResponseDTO b3 = BookingResponseDTO.builder().id("B003").isDeleted(false).build();

        when(bookingService.getAllBooking()).thenReturn(List.of(b1, b2, b3));

        ResponseEntity<BaseResponseDTO<List<BookingResponseDTO>>> response = bookingController.getAllBookings(null, null, null, null, null);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        // Default filter (isInactive == null) akan mengambil yg isDeleted() == false
        assertEquals(2, response.getBody().getData().size());
        assertTrue(response.getBody().getData().stream().anyMatch(b -> b.getId().equals("B001")));
        assertTrue(response.getBody().getData().stream().anyMatch(b -> b.getId().equals("B003")));
        verify(bookingService, times(1)).getAllBooking();
    }

    @Test
    void testGetAllBookings_Success_WithFilters() {
        // Menguji logika filtering internal di controller
        BookingResponseDTO b1 = bookingResponseDTO; 
        BookingResponseDTO b2 = BookingResponseDTO.builder().id("B002").flightId("SQ-ABC-001").status(2).contactEmail("admin@example.com").isDeleted(true).build();
        BookingResponseDTO b3 = BookingResponseDTO.builder().id("B003").flightId("GA-XYZ-001").status(1).contactEmail("user@example.com").isDeleted(false).build();

        when(bookingService.getAllBooking()).thenReturn(List.of(b1, b2, b3));

        // Filter isInactive="y"
        ResponseEntity<BaseResponseDTO<List<BookingResponseDTO>>> responseInactive = bookingController.getAllBookings(null, null, null, "y", null);
        assertEquals(1, responseInactive.getBody().getData().size());
        assertEquals("B002", responseInactive.getBody().getData().get(0).getId());

        // Filter flightNumber="GA-XYZ-001" (default isInactive=false)
        ResponseEntity<BaseResponseDTO<List<BookingResponseDTO>>> responseFlight = bookingController.getAllBookings("GA-XYZ-001", null, null, null, null);
        assertEquals(2, responseFlight.getBody().getData().size()); // B001 dan B003

        // Filter status=2 (default isInactive=false)
        ResponseEntity<BaseResponseDTO<List<BookingResponseDTO>>> responseStatus = bookingController.getAllBookings(null, 2, null, null, null);
        assertEquals(0, responseStatus.getBody().getData().size()); // B002 status 2, tapi deleted

        // Filter keyword="B002"
        ResponseEntity<BaseResponseDTO<List<BookingResponseDTO>>> responseKeyword =
            bookingController.getAllBookings(null, null, null, "y", "B002"); // tambahin isInactive="y"
        assertEquals(1, responseKeyword.getBody().getData().size());
        assertEquals("B002", responseKeyword.getBody().getData().get(0).getId());

        
        // Filter contactEmail (dan keyword) - menguji bug di kode asli
        // b.getContactEmail().toLowerCase().contains(keyword.toLowerCase())
        ResponseEntity<BaseResponseDTO<List<BookingResponseDTO>>> responseEmail = bookingController.getAllBookings(null, null, "admin", null, "admin");
        assertEquals(0, responseEmail.getBody().getData().size()); // b2 tidak lolos filter isInactive
    }

    // --- createBooking ---

    @Test
    void testCreateBooking_Success() {
        // Menguji skenario sukses create booking
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(bookingService.createBooking(any(AddBookingDTO.class))).thenReturn(bookingResponseDTO);

        ResponseEntity<BaseResponseDTO<BookingResponseDTO>> response = bookingController.createBooking(addBookingDTO, bindingResult);

        assertNotNull(response);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("B001", response.getBody().getData().getId());
        assertEquals(bookingResponseDTO.getMessage(), response.getBody().getMessage());
        verify(bookingService, times(1)).createBooking(addBookingDTO);
    }

    @Test
    void testCreateBooking_Fail_ValidationErrors() {
        // Menguji create gagal karena validasi DTO
        when(bindingResult.hasFieldErrors()).thenReturn(true);
        when(bindingResult.getFieldErrors()).thenReturn(List.of(new FieldError("addBookingDTO", "flightId", "Flight id is required")));

        ResponseEntity<BaseResponseDTO<BookingResponseDTO>> response = bookingController.createBooking(addBookingDTO, bindingResult);

        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().getMessage().contains("Flight id is required"));
        verify(bookingService, never()).createBooking(any());
    }

    @Test
    void testCreateBooking_Fail_ServiceReturnsNullId() {
        // Menguji create gagal karena service (misal: flight not found)
        BookingResponseDTO failResponse = BookingResponseDTO.builder().id(null).message("Flight not found").build();
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(bookingService.createBooking(any(AddBookingDTO.class))).thenReturn(failResponse);

        ResponseEntity<BaseResponseDTO<BookingResponseDTO>> response = bookingController.createBooking(addBookingDTO, bindingResult);

        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertNull(response.getBody().getData());
        assertEquals("Flight not found", response.getBody().getMessage());
        verify(bookingService, times(1)).createBooking(addBookingDTO);
    }

    // --- getBooking ---

    @Test
    void testGetBooking_Success() {
        // Menguji get booking by ID sukses
        when(bookingService.getBooking("B001")).thenReturn(bookingResponseDTO);

        ResponseEntity<BaseResponseDTO<BookingResponseDTO>> response = bookingController.getBooking("B001");

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("B001", response.getBody().getData().getId());
        verify(bookingService, times(1)).getBooking("B001");
    }

    @Test
    void testGetBooking_Fail_NotFound() {
        // Menguji get booking by ID gagal (not found)
        BookingResponseDTO failResponse = BookingResponseDTO.builder().id(null).message("Booking not found").build();
        when(bookingService.getBooking("B999")).thenReturn(failResponse);

        ResponseEntity<BaseResponseDTO<BookingResponseDTO>> response = bookingController.getBooking("B999");

        assertNotNull(response);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertNull(response.getBody().getData());
        assertEquals("Booking not found", response.getBody().getMessage());
        verify(bookingService, times(1)).getBooking("B999");
    }

    // --- updateBooking ---

    @Test
    void testUpdateBooking_Success() {
        // Menguji skenario sukses update booking
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(bookingService.updateBooking(any(UpdateBookingDTO.class))).thenReturn(bookingResponseDTO);

        ResponseEntity<BaseResponseDTO<BookingResponseDTO>> response = bookingController.updateBooking("B001", updateBookingDTO, bindingResult);

        assertNotNull(response);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("B001", response.getBody().getData().getId());
        verify(bookingService, times(1)).updateBooking(updateBookingDTO);
    }

    @Test
    void testUpdateBooking_Fail_ValidationErrors() {
        // Menguji update gagal karena validasi DTO
        when(bindingResult.hasFieldErrors()).thenReturn(true);
        when(bindingResult.getFieldErrors()).thenReturn(List.of(new FieldError("updateBookingDTO", "contactEmail", "Email is required")));

        ResponseEntity<BaseResponseDTO<BookingResponseDTO>> response = bookingController.updateBooking("B001", updateBookingDTO, bindingResult);

        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().getMessage().contains("Email is required"));
        verify(bookingService, never()).updateBooking(any());
    }

    @Test
    void testUpdateBooking_Fail_ServiceReturnsNullId() {
        // Menguji update gagal karena service
        BookingResponseDTO failResponse = BookingResponseDTO.builder().id(null).message("Booking already cancelled").build();
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(bookingService.updateBooking(any(UpdateBookingDTO.class))).thenReturn(failResponse);

        ResponseEntity<BaseResponseDTO<BookingResponseDTO>> response = bookingController.updateBooking("B001", updateBookingDTO, bindingResult);

        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertNull(response.getBody().getData());
        assertEquals("Booking already cancelled", response.getBody().getMessage());
        verify(bookingService, times(1)).updateBooking(updateBookingDTO);
    }

    // --- cancelBooking ---

    @Test
    void testCancelBooking_Success() {
        // Menguji skenario sukses cancel booking
        bookingResponseDTO.setMessage("Successfully cancel booking with id B001");
        when(bookingService.deleteBooking("B001")).thenReturn(bookingResponseDTO);

        ResponseEntity<BaseResponseDTO<BookingResponseDTO>> response = bookingController.cancelBooking("B001");

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("B001", response.getBody().getData().getId());
        assertTrue(response.getBody().getMessage().contains("Successfully cancel booking"));
        verify(bookingService, times(1)).deleteBooking("B001");
    }

    @Test
    void testCancelBooking_Fail_NotFound() {
        // Menguji cancel gagal karena not found
        BookingResponseDTO failResponse = BookingResponseDTO.builder().id(null).message("Booking not found").build();
        when(bookingService.deleteBooking("B999")).thenReturn(failResponse);

        ResponseEntity<BaseResponseDTO<BookingResponseDTO>> response = bookingController.cancelBooking("B999");

        assertNotNull(response);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertNull(response.getBody().getData());
        assertEquals("Booking not found", response.getBody().getMessage());
        verify(bookingService, times(1)).deleteBooking("B999");
    }

    @Test
    void testCancelBooking_Fail_BadRequest() {
        // Menguji cancel gagal karena bad request (misal: flight in progress)
        BookingResponseDTO failResponse = BookingResponseDTO.builder().id("B001").message("Failed to delete booking. Flight is not scheduled/delayed.").build();
        when(bookingService.deleteBooking("B001")).thenReturn(failResponse);

        ResponseEntity<BaseResponseDTO<BookingResponseDTO>> response = bookingController.cancelBooking("B001");

        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertNull(response.getBody().getData()); // Data tidak di-set
        assertEquals("Failed to delete booking. Flight is not scheduled/delayed.", response.getBody().getMessage());
        verify(bookingService, times(1)).deleteBooking("B001");
    }

    @Test
    void testCancelBooking_Fail_InternalServerError() {
        // Menguji cancel gagal karena exception
        String exceptionMessage = "Database connection error";
        when(bookingService.deleteBooking("B001")).thenThrow(new RuntimeException(exceptionMessage));

        ResponseEntity<BaseResponseDTO<BookingResponseDTO>> response = bookingController.cancelBooking("B001");

        assertNotNull(response);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertNull(response.getBody().getData());
        assertEquals("Error in server: " + exceptionMessage, response.getBody().getMessage());
        verify(bookingService, times(1)).deleteBooking("B001");
    }

    // --- getBookingStatistics ---

    @Test
    void testGetBookingStatistics_Success() {
        // Menguji get statistics sukses
        int month = 11;
        int year = 2024;
        when(bookingService.generateBookingStatistics(month, year)).thenReturn(bookingStatisticsDTO);

        ResponseEntity<BaseResponseDTO<BookingStatisticsDTO>> response = bookingController.getBookingStatistics(month, year);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(10, response.getBody().getData().getTotalBooking());
        assertEquals("Statistics data retrieved successfully", response.getBody().getMessage());
        verify(bookingService, times(1)).generateBookingStatistics(month, year);
    }

    @Test
    void testGetBookingStatistics_Fail_InvalidMonthLow() {
        // Menguji get statistics gagal karena validasi internal (month < 1)
        ResponseEntity<BaseResponseDTO<BookingStatisticsDTO>> response = bookingController.getBookingStatistics(0, 2024);

        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Month or year is not valid", response.getBody().getMessage());
        verify(bookingService, never()).generateBookingStatistics(anyInt(), anyInt());
    }

    @Test
    void testGetBookingStatistics_Fail_InvalidMonthHigh() {
        // Menguji get statistics gagal karena validasi internal (month > 12)
        ResponseEntity<BaseResponseDTO<BookingStatisticsDTO>> response = bookingController.getBookingStatistics(13, 2024);
        
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        verify(bookingService, never()).generateBookingStatistics(anyInt(), anyInt());
    }

    @Test
    void testGetBookingStatistics_Fail_InvalidYearLow() {
        // Menguji get statistics gagal karena validasi internal (year < 2020)
        ResponseEntity<BaseResponseDTO<BookingStatisticsDTO>> response = bookingController.getBookingStatistics(12, 2019);
        
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        verify(bookingService, never()).generateBookingStatistics(anyInt(), anyInt());
    }

    @Test
    void testGetBookingStatistics_Fail_InvalidYearHigh() {
        // Menguji get statistics gagal karena validasi internal (year > 2100)
        ResponseEntity<BaseResponseDTO<BookingStatisticsDTO>> response = bookingController.getBookingStatistics(12, 2101);
        
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        verify(bookingService, never()).generateBookingStatistics(anyInt(), anyInt());
    }
}