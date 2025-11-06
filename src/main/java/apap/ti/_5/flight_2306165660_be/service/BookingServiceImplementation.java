package apap.ti._5.flight_2306165660_be.service;

import java.time.LocalDateTime;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import apap.ti._5.flight_2306165660_be.dto.helper.BookingStatisticsDTO;
import apap.ti._5.flight_2306165660_be.dto.helper.PassengerSeatDTO;
import apap.ti._5.flight_2306165660_be.dto.request.booking.AddBookingDTO;
import apap.ti._5.flight_2306165660_be.dto.request.booking.UpdateBookingDTO;
import apap.ti._5.flight_2306165660_be.dto.response.BookingResponseDTO;
import apap.ti._5.flight_2306165660_be.dto.response.PassengerResponseDTO;
import apap.ti._5.flight_2306165660_be.model.Booking;
import apap.ti._5.flight_2306165660_be.model.BookingPassenger;
import apap.ti._5.flight_2306165660_be.model.ClassFlight;
import apap.ti._5.flight_2306165660_be.model.Flight;
import apap.ti._5.flight_2306165660_be.model.Passenger;
import apap.ti._5.flight_2306165660_be.model.Seat;
import apap.ti._5.flight_2306165660_be.repository.BookingPassengerRepository;
import apap.ti._5.flight_2306165660_be.repository.BookingRepository;
import apap.ti._5.flight_2306165660_be.repository.ClassFlightRepository;
import apap.ti._5.flight_2306165660_be.repository.FlightRepository;
import apap.ti._5.flight_2306165660_be.repository.PassengerRepository;
import apap.ti._5.flight_2306165660_be.repository.SeatRepository;

@Service
public class BookingServiceImplementation implements BookingService {
    private BookingRepository bookingRepository;
    private FlightRepository flightRepository;
    private ClassFlightRepository classFlightRepository;
    private PassengerRepository passengerRepository;
    private SeatRepository seatRepository;
    private BookingPassengerRepository bookingPassengerRepository;
    private PassengerService passengerService;

    public BookingServiceImplementation(
            BookingRepository bookingRepository,
            FlightRepository flightRepository,
            ClassFlightRepository classFlightRepository,
            PassengerRepository passengerRepository,
            SeatRepository seatRepository,
            BookingPassengerRepository bookingPassengerRepository,
            PassengerService passengerService
        ) {
        this.bookingRepository = bookingRepository;
        this.flightRepository = flightRepository;
        this.classFlightRepository = classFlightRepository;
        this.passengerRepository = passengerRepository;
        this.seatRepository = seatRepository;
        this.bookingPassengerRepository = bookingPassengerRepository;
        this.passengerService = passengerService;
    }

    public BookingResponseDTO createBooking(AddBookingDTO addBookingDTO){
        // validasi flight
        Flight flight = flightRepository.findById(addBookingDTO.getFlightId()).orElse(null);
        if (flight == null) {
            return BookingResponseDTO.builder().message("Failed to create booking. Flight associated with this booking (" + addBookingDTO.getFlightId() + " not found.").build();
        } else if (flight.getStatus() != 1) {
            return BookingResponseDTO.builder().message("Failed to create booking. Flight associated with this booking (" + addBookingDTO.getFlightId() + " is not scheduled.").build();
        } else if (flight.isDeleted()) {
            return BookingResponseDTO.builder().message("Failed to create booking. Flight associated with this booking (" + addBookingDTO.getFlightId() + " is cancelled/deleted.").build();
        }

        // validasi classFlight
        ClassFlight classFlight = classFlightRepository.findById(addBookingDTO.getClassFlightId()).orElse(null);
        if (classFlight == null) {
            return BookingResponseDTO.builder().message("Failed to create booking. Flight class associated with this booking (" + addBookingDTO.getClassFlightId() + " not found.").build();
        }

        // validasi jumlah passenger
        if (addBookingDTO.getPassangerSeatList().size() <= 0) {
            return BookingResponseDTO.builder().message("Failed to create booking. There must be minimum 1 passenger associated with this booking.").build();
        } else if (addBookingDTO.getPassangerSeatList().size() > 10) {
            return BookingResponseDTO.builder().message("Failed to create booking. There must be maximum 10 passenger associated with this booking.").build();
        }

        // validasi passenger
        for (UUID passengerId : addBookingDTO.getPassangerSeatList().stream()
                .map(ps -> ps.getPassengerId()).toArray(UUID[]::new)) {
            Passenger passenger = passengerRepository.findById(passengerId).orElse(null);

            if (passenger == null) {
                return BookingResponseDTO.builder().message("Failed to create booking. Passenger associated with this booking (" + passengerId + " not found.").build();
            }
        }

        // Validasi kursi yang dipilih
        for (PassengerSeatDTO pair: addBookingDTO.getPassangerSeatList()) {
            int seatId = pair.getSeatId();
            Seat seat = seatRepository.findById(seatId).orElse(null);
            if (seat == null) {
                return BookingResponseDTO.builder().message("Failed to create booking. Seat selected is not found.").build();
            } else if (seat.isBooked()) {
                return BookingResponseDTO.builder().message("Failed to create booking. Seat " + seat.getSeatCode() + " is already booked.").build();
            }
        }

        // Mark seat yang dipilih dan tambahkan ke passenger seat list
        for (PassengerSeatDTO pair: addBookingDTO.getPassangerSeatList()) {
            int seatId = pair.getSeatId();
            Seat seat = seatRepository.findById(seatId).orElse(null);
            Passenger passenger = passengerRepository.findById(pair.getPassengerId()).orElse(null);
            seat.setBooked(true);
            seat.setPassenger(passenger);
            seatRepository.save(seat);

            passenger.getSeatList().add(seat);
            passengerRepository.save(passenger);
        }

        // buat booking id
        String bookingId = "";
        bookingId += addBookingDTO.getFlightId();
        bookingId += "-";
        bookingId += flight.getOriginAirport().getCode();
        bookingId += "-";
        bookingId += flight.getDestinationAirport().getCode();
        bookingId += "-";

        List<Booking> bookingsExisting = bookingRepository.findByIdStartingWith(bookingId);
        int maxNumber = bookingsExisting.stream()
            .mapToInt(book -> Integer.parseInt(book.getId().substring(book.getId().length()-2)))
            .max()
            .orElse(0);
        bookingId += String.format("%03d", maxNumber+1);

        // buat booking
        Booking booking = Booking.builder()
                    .id(bookingId)
                    .flight(flight)
                    .classFlight(classFlight)
                    .email(addBookingDTO.getContactEmail())
                    .phone(addBookingDTO.getContactPhone())
                    .passengerCount(addBookingDTO.getPassengerCount())
                    .status(1)
                    .totalPrice(classFlight.getPrice()*addBookingDTO.getPassengerCount())
                    .build();
        Booking bookingSaved = bookingRepository.save(booking);
        
        // buat booking passenger
        for (PassengerSeatDTO pair: addBookingDTO.getPassangerSeatList()) {
            Passenger passenger = passengerRepository.findById(pair.getPassengerId()).orElse(null);
            BookingPassenger bookingPassenger = BookingPassenger.builder()
                        .booking(bookingSaved)
                        .passenger(passenger)
                        .build();
            bookingPassengerRepository.save(bookingPassenger);
        }
        return convertToBookingResponseDTO(bookingSaved, "Successfully create a new booking.");
    }

    public List<BookingResponseDTO> getAllBooking(){
        List<Booking> allBookings = bookingRepository.findAll();

        return allBookings.stream()
                .map(booking -> convertToBookingResponseDTO(booking))
                .collect(Collectors.toList());
    }

    public BookingResponseDTO getBooking(String id){
        Booking booking = bookingRepository.findById(id).orElse(null);
        
        if (booking == null) {
            return BookingResponseDTO.builder().message("Failed to find booking. Booking with id " + id + " is not found.").build();
        }
        
        return convertToBookingResponseDTO(booking, "Booking data retrieved successfully");
    }

    public BookingResponseDTO updateBooking(UpdateBookingDTO updateBookingDTO){
        // Validasi apakah booking ada
        Booking booking = bookingRepository.findById(updateBookingDTO.getId()).orElse(null);
        if (booking == null) {
            return BookingResponseDTO.builder().message("Failed to update booking. Booking with id " + updateBookingDTO.getId() + " is not found.").build();
        }

        // Validasi status booking
        if (booking.getStatus() != 1 || booking.getStatus() != 2) {
            return BookingResponseDTO.builder().message("Failed to update booking. Booking with id " + updateBookingDTO.getId() + " is cancelled/rescheduled.").build();
        }

        // Validasi status flight
        Flight flight = booking.getFlight();
        if (flight.getStatus() != 1 || flight.getStatus() != 4) {
            return BookingResponseDTO.builder().message("Failed to update booking. Booking with id " + updateBookingDTO.getId() + " is cancelled/rescheduled.").build();
        }

        // validasi classFlight
        ClassFlight classFlight = classFlightRepository.findById(updateBookingDTO.getClassFlightId()).orElse(null);
        if (classFlight == null) {
            return BookingResponseDTO.builder().message("Failed to create booking. Flight class associated with this booking (" + updateBookingDTO.getClassFlightId() + " not found.").build();
        }

        // validasi jumlah passenger
        if (updateBookingDTO.getPassangerSeatList().size() <= 0) {
            return BookingResponseDTO.builder().message("Failed to create booking. There must be minimum 1 passenger associated with this booking.").build();
        } else if (updateBookingDTO.getPassangerSeatList().size() > 10) {
            return BookingResponseDTO.builder().message("Failed to create booking. There must be maximum 10 passenger associated with this booking.").build();
        }

        // Validasi jumlah kursi
        if (classFlight.getAvailableSeats() < updateBookingDTO.getPassangerSeatList().size()) {
            return BookingResponseDTO.builder().message("Failed to create booking. There is not enough seat in this class.").build();
        }

        // validasi passenger
        List<UUID> passengerIds = new ArrayList<>();
        for (UUID passengerId : updateBookingDTO.getPassangerSeatList().stream()
                .map(ps -> ps.getPassengerId()).toArray(UUID[]::new)) {
            Passenger passenger = passengerRepository.findById(passengerId).orElse(null);

            if (passenger == null) {
                return BookingResponseDTO.builder().message("Failed to create booking. Passenger associated with this booking (" + passengerId + " not found.").build();
            }
            passengerIds.add(passenger.getId());
        }

        // Unmark kursi sebelumnya dan hapus seat dari seat list passenger
        for (Seat seat: seatRepository.findByClassFlight_Flight_Id(flight.getId())) {
            if (passengerIds.contains(seat.getPassenger().getId())) {
                seat.setBooked(false);
                seat.setPassenger(null);
                seatRepository.save(seat);
            }

            Passenger passenger = passengerRepository.findById(seat.getPassenger().getId()).orElse(null);
            passenger.getSeatList().remove(seat);
            passengerRepository.save(passenger);
        }

        // Mark kursi baru dan tambahkan kursi ke passenger seat list
        for (PassengerSeatDTO pair: updateBookingDTO.getPassangerSeatList()) {
            int seatId = pair.getSeatId();
            Seat seat = seatRepository.findById(seatId).orElse(null);
            Passenger passenger = passengerRepository.findById(pair.getPassengerId()).orElse(null);
            if (seat == null) {
                return BookingResponseDTO.builder().message("Failed to create booking. Seat selected is not found.").build();
            } else if (seat.isBooked()) {
                return BookingResponseDTO.builder().message("Failed to create booking. Seat " + seat.getSeatCode() + " is already booked.").build();
            } else {
                seat.setBooked(true);
                seat.setPassenger(passenger);
                seatRepository.save(seat);
            }

            passenger.getSeatList().add(seat);
            passengerRepository.save(passenger);
        }

        // update booking
        booking = booking.toBuilder()
                    .classFlight(classFlight)
                    .email(updateBookingDTO.getContactEmail())
                    .phone(updateBookingDTO.getContactPhone())
                    .passengerCount(passengerIds.size())
                    .totalPrice(classFlight.getPrice()*passengerIds.size())
                    .build();
        return convertToBookingResponseDTO(booking, "Successfully update booking with id " + booking.getId());
    }

    public BookingResponseDTO deleteBooking(String id){
        Booking booking = bookingRepository.findById(id).orElse(null);
        if (booking == null) {
            return BookingResponseDTO.builder().message("Failed to delete booking. Booking with id " + id + " is not found.").build();
        }

        // Validasi status
        if (booking.getStatus() != 1 || booking.getStatus() != 2) {
            return BookingResponseDTO.builder().message("Failed to delete booking. Booking is cancelled/rescheduled.").build();
        }

        // Validasi flight
        Flight flight = booking.getFlight();
        if (flight.getStatus() != 1 || flight.getStatus() != 4) {
            return BookingResponseDTO.builder().message("Failed to delete booking. Flight is not scheduled/delayed.").build();
        }

        booking.setStatus(5);
        bookingRepository.save(booking);

        bookingRepository.delete(booking);
        String message = "Successfully cancel booking with id " + booking.getId();
        if (booking.getStatus() == 1) {
            message += ". You will get a refund from the airline.";
        }
        return convertToBookingResponseDTO(booking, message);
    }

    public BookingStatisticsDTO generateBookingStatistics(int month) {
        LocalDateTime start = LocalDateTime.of(2025, month, 1, 0, 0);
        LocalDateTime end = start.plusMonths(1).minusNanos(1);
        
        List<Booking> bookings = bookingRepository.findByCreatedAtBetween(start, end);

        int totalRevenue = 0;
        Map<String, Integer> mapFlightBookingCount = new HashMap<>();
        
        for (Booking booking: bookings) {
            String flightId = booking.getFlight().getId();
            if (mapFlightBookingCount.containsKey(flightId)) {
                mapFlightBookingCount.put(flightId, mapFlightBookingCount.get(flightId)+1);
            } else {
                mapFlightBookingCount.put(flightId, 1);
            }
            totalRevenue += booking.getTotalPrice();
        }

        Optional<Map.Entry<String, Integer>> maxEntry = mapFlightBookingCount.entrySet()
            .stream()
            .max(Map.Entry.comparingByValue());

        String mostBookedFlight = maxEntry
            .map(Map.Entry::getKey)
            .orElse("Tidak ada data");

        int mostBookedFlightBookings = maxEntry
            .map(Map.Entry::getValue)
            .orElse(0);
        return BookingStatisticsDTO.builder()
                    .totalBooking(bookings.size())
                    .totalRevenue(totalRevenue)
                    .topPerformanceFlight(mostBookedFlight)
                    .topPerformanceFlightBookings(mostBookedFlightBookings)
                    .month(start.getMonth().getDisplayName(TextStyle.FULL, Locale.of("en", "EN")))
                    .build();
    }

    private BookingResponseDTO convertToBookingResponseDTO(Booking booking) {
        return convertToBookingResponseDTO(booking, "");
    }

    private BookingResponseDTO convertToBookingResponseDTO(Booking booking, String message) {
        if (booking == null) {
            return null;
        }

        List<BookingPassenger> bookingPassengers = bookingPassengerRepository.findByBooking_Id(booking.getId());
        List<Passenger> passengers = bookingPassengers.stream().map(b -> b.getPassenger()).toList();
        List<PassengerResponseDTO> passengerDtos = passengers.stream().map(p -> passengerService.convertToPassengerResponseDTO(p, "")).toList();

        BookingResponseDTO bookingDto = BookingResponseDTO.builder()
            .id(booking.getId())
            .flightId(booking.getFlight().getId())
            .originAirportCode(booking.getFlight().getOriginAirport().getCode())
            .destinationAirportCode(booking.getFlight().getDestinationAirport().getCode())
            .departureTime(booking.getFlight().getDepartureTime())
            .arrivalTime(booking.getFlight().getArrivalTime())
            .terminal(booking.getFlight().getTerminal())
            .gate(booking.getFlight().getGate())
            .classFlight(booking.getClassFlight().getClassType())
            .contactEmail(booking.getEmail())
            .contactPhone(booking.getPhone())
            .passengerCount(booking.getPassengerCount())
            .status(booking.getStatus())
            .totalPrice(booking.getTotalPrice())
            .passengerList(passengerDtos)
            .message(message)
            .createdAt(booking.getCreatedAt())
            .updatedAt(booking.getUpdatedAt())
            .build();
        return bookingDto;
    }
}