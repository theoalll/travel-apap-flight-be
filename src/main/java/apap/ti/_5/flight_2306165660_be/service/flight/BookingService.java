package apap.ti._5.flight_2306165660_be.service.flight;

import java.util.List;

import apap.ti._5.flight_2306165660_be.dto.flight.helper.BookingChartResponseDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.request.booking.AddBookingDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.request.booking.UpdateBookingDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.response.BookingResponseDTO;


public interface BookingService {
    BookingResponseDTO createBooking(AddBookingDTO addBookingDTO);

    List<BookingResponseDTO> getAllBooking();

    BookingResponseDTO getBooking(String id);

    BookingResponseDTO updateBooking(UpdateBookingDTO updateBookingDTO);

    BookingResponseDTO deleteBooking(String id);

    BookingChartResponseDTO getBookingChartData(int month, int year);

    int getBookingCreatedTodayQty();

    BookingResponseDTO paymentCallback(String id);
}
