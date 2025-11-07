package apap.ti._5.flight_2306165660_be.service;

import java.util.List;

import apap.ti._5.flight_2306165660_be.dto.helper.BookingStatisticsDTO;
import apap.ti._5.flight_2306165660_be.dto.request.booking.AddBookingDTO;
import apap.ti._5.flight_2306165660_be.dto.request.booking.UpdateBookingDTO;
import apap.ti._5.flight_2306165660_be.dto.response.BookingResponseDTO;


public interface BookingService {
    BookingResponseDTO createBooking(AddBookingDTO addBookingDTO);

    List<BookingResponseDTO> getAllBooking();

    BookingResponseDTO getBooking(String id);

    BookingResponseDTO updateBooking(UpdateBookingDTO updateBookingDTO);

    BookingResponseDTO deleteBooking(String id);

    BookingStatisticsDTO generateBookingStatistics(int month, int year);

    int getBookingCreatedTodayQty();
}
