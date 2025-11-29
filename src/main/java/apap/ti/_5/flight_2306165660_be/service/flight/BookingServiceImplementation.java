package apap.ti._5.flight_2306165660_be.service.flight;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import apap.ti._5.flight_2306165660_be.dto.flight.external.request.AddBillDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.external.response.BillResponseDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.external.response.CustomerResponseDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.helper.BookingChartItemDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.helper.BookingChartResponseDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.helper.PassengerSeatDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.request.booking.AddBookingDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.request.booking.UpdateBookingDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.response.BookingResponseDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.response.PassengerResponseDTO;
import apap.ti._5.flight_2306165660_be.model.flight.Booking;
import apap.ti._5.flight_2306165660_be.model.flight.BookingPassenger;
import apap.ti._5.flight_2306165660_be.model.flight.ClassFlight;
import apap.ti._5.flight_2306165660_be.model.flight.Flight;
import apap.ti._5.flight_2306165660_be.model.flight.Passenger;
import apap.ti._5.flight_2306165660_be.model.flight.Seat;
import apap.ti._5.flight_2306165660_be.repository.flight.BookingPassengerRepository;
import apap.ti._5.flight_2306165660_be.repository.flight.BookingRepository;
import apap.ti._5.flight_2306165660_be.repository.flight.ClassFlightRepository;
import apap.ti._5.flight_2306165660_be.repository.flight.FlightRepository;
import apap.ti._5.flight_2306165660_be.repository.flight.PassengerRepository;
import apap.ti._5.flight_2306165660_be.repository.flight.SeatRepository;
import apap.ti._5.flight_2306165660_be.security.jwt.JwtToAuthPrincipalConverter;
import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class BookingServiceImplementation implements BookingService {
    private BookingRepository bookingRepository;
    private FlightRepository flightRepository;
    private ClassFlightRepository classFlightRepository;
    private PassengerRepository passengerRepository;
    private SeatRepository seatRepository;
    private BookingPassengerRepository bookingPassengerRepository;
    private PassengerService passengerService;
    private ExternalApiService externalApiService;
    private JwtToAuthPrincipalConverter jwtToAuthPrincipalConverter;

    /**
     * Create a new booking.
     *
     * @param addBookingDTO contains the necessary information to create a new booking
     * @return a BookingResponseDTO containing the result of the booking creation
     */
    public BookingResponseDTO createBooking(AddBookingDTO addBookingDTO){
        // validasi customer
        CustomerResponseDTO customer = externalApiService.getCustomerByEmail(addBookingDTO.getContactEmail());

        if (customer == null) {
            return BookingResponseDTO.builder().message("Failed to create booking. Customer associated with this booking (" + addBookingDTO.getContactEmail() + " not found in profile Service.").build();
        }

        String flightId = addBookingDTO.getFlightId();
        if (flightId == null) {
            return BookingResponseDTO.builder().message("Failed to create booking. Flight associated with this booking (" + addBookingDTO.getFlightId() + " not found.").build();
        }
        
        // validasi flight
        Flight flight = flightRepository.findById(flightId).orElse(null);
        if (flight == null) {
            return BookingResponseDTO.builder().message("Failed to create booking. Flight associated with this booking (" + flightId + " not found.").build();
        } else if (! (flight.getStatus() == 1 || flight.getStatus() == 4)) { // scheduled or delayed, sesuai backlog 186
            return BookingResponseDTO.builder().message("Failed to create booking. Flight associated with this booking (" + flightId + " is not scheduled.").build();
        } else if (flight.isDeleted()) {
            return BookingResponseDTO.builder().message("Failed to create booking. Flight associated with this booking (" + flightId + " is cancelled/deleted.").build();
        }

        // validasi classFlight
        ClassFlight classFlight = classFlightRepository.findById(addBookingDTO.getClassFlightId()).orElse(null);
        if (classFlight == null) {
            return BookingResponseDTO.builder().message("Failed to create booking. Flight class associated with this booking (" + addBookingDTO.getClassFlightId() + " not found.").build();
        }

        if (classFlight.getAvailableSeats() < addBookingDTO.getPassengerCount()) {
            return BookingResponseDTO.builder().message("Failed to create booking. Not enough available seats in class " + classFlight.getClassType() + ".").build();
        }

        // validasi jumlah passenger
        if (addBookingDTO.getPassangerSeatList().size() <= 0) {
            return BookingResponseDTO.builder().message("Failed to create booking. There must be minimum 1 passenger associated with this booking.").build();
        } else if (addBookingDTO.getPassangerSeatList().size() > 10) {
            return BookingResponseDTO.builder().message("Failed to create booking. There must be maximum 10 passenger associated with this booking.").build();
        }

        // validasi passenger
        for (UUID passengerId: addBookingDTO.getPassangerSeatList().stream()
                .map(ps -> ps.getPassengerId()).toArray(UUID[]::new)) {
            if (passengerId == null) {
                return BookingResponseDTO.builder().message("Failed to create booking. Passenger associated with this booking (" + passengerId + " not found.").build();
            }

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
                return BookingResponseDTO.builder().message("Failed to update booking. Seat selected is not found.").build();
            } else if (seat.isBooked()) {
                return BookingResponseDTO.builder().message("Failed to create booking. Seat " + seat.getSeatCode() + " is already booked.").build();
            }
        }

        // Mark seat yang dipilih dan tambahkan ke passenger seat list
        for (PassengerSeatDTO pair: addBookingDTO.getPassangerSeatList()) {
            int seatId = pair.getSeatId();
            Seat seat = seatRepository.findById(seatId).orElse(null);

            UUID passengerId = pair.getPassengerId();
            if (passengerId == null) {
                return BookingResponseDTO.builder().message("Failed to create booking. Passenger associated with this booking (" + passengerId + " not found.").build();
            }

            Passenger passenger = passengerRepository.findById(passengerId).orElse(null);
            seat.setBooked(true);
            seat.setPassenger(passenger);
            seatRepository.save(seat);

            passenger.getSeatList().add(seat);
            passengerRepository.save(passenger);

            // kurangin available seat di class
            int available = seat.getClassFlight().getAvailableSeats();
            seat.getClassFlight().setAvailableSeats(available-1);
        }

        if (classFlight.getAvailableSeats() < 0) {
            return BookingResponseDTO.builder().message("Failed to create booking. Not enough available seats in class " + classFlight.getClassType() + ".").build();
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

        float totalPrice = classFlight.getPrice()*addBookingDTO.getPassengerCount();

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

        if (booking == null) {
            return BookingResponseDTO.builder().message("Failed to create booking.").build();
        }
        
        Booking bookingSaved = bookingRepository.save(booking);

        AddBillDTO addBillDTO = AddBillDTO.builder()
            .customerId(customer.getId())
            .serviceName("Flight")
            .serviceReferenceId(bookingId)
            .description("Payment for flight booking with id " +  bookingId)
            .amount((long)totalPrice)
            .build();
        BillResponseDTO response = externalApiService.createBill(addBillDTO);

        System.out.println(response);
        
        if (response.getId() == null) {
            this.deleteBooking(bookingSaved.getId());

            for (PassengerSeatDTO pair: addBookingDTO.getPassangerSeatList()) {
                int seatId = pair.getSeatId();
                Seat seat = seatRepository.findById(seatId).orElse(null);
                if (seat == null) {
                    return BookingResponseDTO.builder().message("Failed to create booking. Seat selected is not found.").build();
                } else if (seat.isBooked()) {
                    seat.setBooked(false);
                    seat.setPassenger(null);
                    seatRepository.save(seat);
                }
            }
            return BookingResponseDTO.builder().message("Failed to create booking. Error creating bill for this booking: " + response.getMessage()).build();
        }

        // buat booking passenger
        for (PassengerSeatDTO pair: addBookingDTO.getPassangerSeatList()) {
            UUID passengerId = pair.getPassengerId();
            if (passengerId == null) {
                return BookingResponseDTO.builder().message("Failed to create booking. Passenger associated with this booking (" + passengerId + " not found.").build();
            }

            Passenger passenger = passengerRepository.findById(passengerId).orElse(null);
            BookingPassenger bookingPassenger = BookingPassenger.builder()
                        .booking(bookingSaved)
                        .passenger(passenger)
                        .build();
            if (bookingPassenger == null) {
                return BookingResponseDTO.builder().message("Failed to create booking. Error creating booking passenger.").build();
            }

            bookingPassengerRepository.save(bookingPassenger);
        }
        return convertToBookingResponseDTO(bookingSaved, "Successfully create a new booking.");
    }

    /**
     * Get all bookings data.
     * 
     * This method will return all bookings data if the user is an admin.
     * If the user is a customer, it will return all bookings data associated with the customer's email.
     * 
     * @return List of BookingResponseDTO containing all bookings data
     */
    public List<BookingResponseDTO> getAllBooking(){
        String role = jwtToAuthPrincipalConverter.getAuthenticatedPrincipal().getRole();
        String email = jwtToAuthPrincipalConverter.getAuthenticatedPrincipal().getEmail();

        List<Booking> allBookings = bookingRepository.findAll();

        if (role.equals("CUSTOMER")) {
            allBookings = bookingRepository.findByEmail(email);
        }

        return allBookings.stream()
                .map(booking -> convertToBookingResponseDTO(booking))
                .collect(Collectors.toList());
    }

    /**
     * Get a booking by id.
     * 
     * @param id - ID of the booking to be retrieved
     * @return ResponseEntity of BaseResponseDTO containing booking response DTO
     */
    public BookingResponseDTO getBooking(String id){
        if (id == null) {
            return BookingResponseDTO.builder().message("Failed to find booking. ID is null.").build();
        }

        Booking booking = bookingRepository.findById(id).orElse(null);
        
        if (booking == null) {
            return BookingResponseDTO.builder().message("Failed to find booking. Booking with id " + id + " is not found.").build();
        }
        
        return convertToBookingResponseDTO(booking, "Booking data retrieved successfully");
    }

    /**
     * Update a booking.
     * 
     * @param updateBookingDTO - The updated booking data
     * @return ResponseEntity of BaseResponseDTO containing booking response DTO
     */
    public BookingResponseDTO updateBooking(UpdateBookingDTO updateBookingDTO){
        String bookingId = updateBookingDTO.getId();
        if (bookingId == null) {
            return BookingResponseDTO.builder().message("Failed to update booking. ID is null.").build();
        }

        // cek booking
        Booking booking = bookingRepository.findById(bookingId).orElse(null);
        if (booking == null) {
            return BookingResponseDTO.builder()
                .message("Failed to update booking. Booking with id " + bookingId + " is not found.")
                .build();
        }

        // cek status booking
        if (!(booking.getStatus() == 1 || booking.getStatus() == 2)) {
            return BookingResponseDTO.builder()
                .message("Failed to update booking. Booking with id " + bookingId + " is cancelled/rescheduled.")
                .build();
        }

        // cek status flight
        Flight flight = booking.getFlight();
        if (!(flight.getStatus() == 1 || flight.getStatus() == 4)) {
            return BookingResponseDTO.builder()
                .message("Failed to update booking. Booking with id " + bookingId + " is already in flight/finished/cancelled.")
                .build();
        }

        // cek class flight
        ClassFlight classFlight = classFlightRepository.findById(updateBookingDTO.getClassFlightId()).orElse(null);
        if (classFlight == null) {
            return BookingResponseDTO.builder()
                .message("Failed to update booking. Flight class with id " + updateBookingDTO.getClassFlightId() + " not found.")
                .build();
        }

        // cek jumlah penumpang
        int newPassengerCount = updateBookingDTO.getPassangerSeatList().size();
        if (newPassengerCount <= 0) {
            return BookingResponseDTO.builder()
                .message("Failed to update booking. There must be minimum 1 passenger.")
                .build();
        } else if (newPassengerCount > 10) {
            return BookingResponseDTO.builder()
                .message("Failed to update booking. Maximum 10 passengers allowed.")
                .build();
        }

        // cek ketersediaan kursi
        int currentBookedSeats = booking.getPassengerCount();
        if (classFlight.getAvailableSeats() < currentBookedSeats) {
            return BookingResponseDTO.builder()
                .message("Failed to update booking. Not enough seats available in this class.")
                .build();
        }

        // cek semua passenger ada
        for (UUID passengerId : updateBookingDTO.getPassangerSeatList().stream().map(PassengerSeatDTO::getPassengerId).toList()) {
            if (passengerId == null) {
                return BookingResponseDTO.builder()
                    .message("Failed to update booking. Passenger id is null.")
                    .build();
            }

            if (!passengerRepository.existsById(passengerId)) {
                return BookingResponseDTO.builder()
                    .message("Failed to update booking. Passenger with id " + passengerId + " not found.")
                    .build();
            }
        }

        // hapus kursi lama yang sudah dibooking
        List<BookingPassenger> oldBookingPassengers = bookingPassengerRepository.findByBooking_Id(booking.getId());
        for (BookingPassenger bp : oldBookingPassengers) {
            Seat seat = bp.getPassenger().getSeatList().stream()
                            .filter(s -> s.getClassFlight().getId() == classFlight.getId())
                            .findFirst().orElse(null);
            if (seat != null) {
                seat.setBooked(false);
                seat.setPassenger(null);
                seatRepository.save(seat);

                Passenger passenger = bp.getPassenger();
                passenger.getSeatList().remove(seat);
                passengerRepository.save(passenger);
            }
            bookingPassengerRepository.delete(bp);
        }

        // mark kursi baru
        for (PassengerSeatDTO psd : updateBookingDTO.getPassangerSeatList()) {
            Seat seat = seatRepository.findById(psd.getSeatId()).orElse(null);

            UUID passengerId = psd.getPassengerId();
            if (passengerId == null) {
                return BookingResponseDTO.builder()
                    .message("Failed to update booking. Passenger id is null.")
                    .build();
            }
            Passenger passenger = passengerRepository.findById(passengerId).orElse(null);

            if (seat == null) {
                return BookingResponseDTO.builder()
                    .message("Failed to update booking. Seat with id " + psd.getSeatId() + " not found.")
                    .build();
            }
            if (seat.isBooked()) {
                return BookingResponseDTO.builder()
                    .message("Failed to update booking. Seat " + seat.getSeatCode() + " is already booked.")
                    .build();
            }

            seat.setBooked(true);
            seat.setPassenger(passenger);
            seatRepository.save(seat);

            passenger.getSeatList().add(seat);
            passengerRepository.save(passenger);

            BookingPassenger newBookingPassenger = BookingPassenger.builder()
                                        .booking(booking)
                                        .passenger(passenger)
                                        .build();
            if (newBookingPassenger == null) {
                return BookingResponseDTO.builder()
                    .message("Failed to update booking. Booking passenger is null.")
                    .build();
            }
            
            bookingPassengerRepository.save(newBookingPassenger);
        }

        // update booking
        booking.setClassFlight(classFlight);
        booking.setEmail(updateBookingDTO.getContactEmail());
        booking.setPhone(updateBookingDTO.getContactPhone());
        booking.setPassengerCount(newPassengerCount);
        booking.setTotalPrice(classFlight.getPrice() * newPassengerCount);

        Booking updatedBooking = bookingRepository.save(booking);
        return convertToBookingResponseDTO(updatedBooking, "Successfully updated booking with id " + booking.getId());
    }

    /**
     * Delete a booking.
     * 
     * @param id - ID of the booking to be deleted
     * @return ResponseEntity containing BaseResponseDTO with Booking response DTO
     * @throws Exception - If there is an error in the server
     */
    public BookingResponseDTO deleteBooking(String id) {
        if (id == null) {
            return BookingResponseDTO.builder()
                .message("Failed to delete booking. Booking id is null.")
                .build();
        }

        try {
            Booking booking = bookingRepository.findById(id).orElse(null);
            if (booking == null) {
                return BookingResponseDTO.builder()
                    .message("Failed to delete booking. Booking with id " + id + " is not found.")
                    .build();
            }

            if (booking.getStatus() != 1) {
                return BookingResponseDTO.builder()
                    .message("Failed to delete booking. Booking is already paid or cancelled/rescheduled.")
                    .build();
            }

            Flight flight = booking.getFlight();
            if (!(flight.getStatus() == 1 || flight.getStatus() == 4)) {
                return BookingResponseDTO.builder()
                    .message("Failed to delete booking. Flight is already in air (flight must be scheduled/delayed to be deleted).")
                    .build();
            }

            // hapus kursi lama yang sudah dibooking
            List<BookingPassenger> oldBookingPassengers = bookingPassengerRepository.findByBooking_Id(booking.getId());
            for (BookingPassenger bp : oldBookingPassengers) {
                Seat seat = bp.getPassenger().getSeatList().stream()
                                .filter(s -> s.getClassFlight().getId() == booking.getClassFlight().getId())
                                .findFirst().orElse(null);
                if (seat != null) {
                    seat.setBooked(false);
                    seat.setPassenger(null);
                    seatRepository.save(seat);

                    Passenger passenger = bp.getPassenger();
                    passenger.getSeatList().remove(seat);
                    passengerRepository.save(passenger);
                    booking.getClassFlight().setAvailableSeats(booking.getClassFlight().getAvailableSeats()+1);
                }
                bookingPassengerRepository.delete(bp);
            }

            booking.setStatus(3);
            booking.setDeleted(true);
            bookingRepository.save(booking);

            String message = "Successfully cancel booking with id " + booking.getId();
            return convertToBookingResponseDTO(booking, message);

        } catch (Exception e) {
            e.printStackTrace(); 
            return BookingResponseDTO.builder()
                .message("Server error: " + e.getMessage())
                .build();
        }
    }


    /**
     * Retrieve chart statistics for a given month and year.
     * 
     * @param month - Month of the year (1-12)
     * @param year - Year of the statistics (2000-2100)
     * @return ResponseEntity containing BaseResponseDTO with booking chart response DTO
     */
    @Override
    public BookingChartResponseDTO getBookingChartData(int month, int year) {
        LocalDateTime start = LocalDateTime.of(year, month, 1, 0, 0);
        LocalDateTime end = start.plusMonths(1).minusNanos(1);

        // Ambil raw data dari repository (Group by Flight)
        List<Object[]> results = bookingRepository.findBookingStatisticsPerFlight(start, end);

        List<BookingChartItemDTO> flightStats = new ArrayList<>();
        long totalBookingsAll = 0;
        double totalRevenueAll = 0;

        for (Object[] row : results) {
            Flight flight = (Flight) row[0];
            Long count = (Long) row[1];
            Double revenue = (Double) row[2]; // Sum totalPrice (float di DB, jadi double di JPQL sum)

            if (revenue == null) revenue = 0.0;

            flightStats.add(BookingChartItemDTO.builder()
                .flightId(flight.getId())
                .airlineName(flight.getAirline().getName())
                .origin(flight.getOriginAirport().getCode())
                .destination(flight.getDestinationAirport().getCode())
                .totalBookings(count)
                .totalRevenue(revenue)
                .build());

            totalBookingsAll += count;
            totalRevenueAll += revenue;
        }

        // Cari Top Performer berdasarkan jumlah booking
        String topPerformer = "No Data";
        if (!flightStats.isEmpty()) {
            BookingChartItemDTO top = flightStats.stream()
                .max(Comparator.comparing(BookingChartItemDTO::getTotalBookings))
                .orElse(null);
            
            if (top != null) {
                topPerformer = top.getFlightId() + " (" + top.getOrigin() + "-" + top.getDestination() + ")";
            }
        }

        return BookingChartResponseDTO.builder()
            .flights(flightStats)
            .summaryTotalBookings(totalBookingsAll)
            .summaryTotalRevenue(totalRevenueAll)
            .topPerformer(topPerformer)
            .build();
    }
    
        /**
         * Process payment callback for a booking.
         * 
         * @param id - ID of the booking to process payment callback for
         * @return ResponseEntity containing BaseResponseDTO with booking response DTO
         */
    @Override
    public BookingResponseDTO paymentCallback(String id) {
        if (id == null) {
            return BookingResponseDTO.builder().message("Failed to process payment callback. Booking id is null.").build();
        }
        
        Booking booking = bookingRepository.findById(id).orElse(null);
        if (booking == null) {
            return BookingResponseDTO.builder().message("Failed to process payment callback. Booking with id " + id + " is not found.").build();
        }
        booking.setStatus(2); // set status to paid
        Booking updatedBooking = bookingRepository.save(booking);
        return convertToBookingResponseDTO(updatedBooking, "Payment callback processed successfully.");
    }

    /**
     * Get the number of bookings created today.
     * 
     * @return Number of bookings created today.
     */
    @Override
    public int getBookingCreatedTodayQty() {
        LocalDate today = LocalDate.now();
        LocalDateTime startOfDay = today.atStartOfDay();
        LocalDateTime endOfDay = today.atTime(LocalTime.MAX);

        return bookingRepository.countByCreatedAtBetween(startOfDay, endOfDay);
    }


    private BookingResponseDTO convertToBookingResponseDTO(Booking booking) {
        return convertToBookingResponseDTO(booking, "");
    }

    /**
     * Convert a booking to a booking response DTO.
     * 
     * @param booking The booking to be converted
     * @param message The message to be included in the booking response DTO
     * @return The converted booking response DTO
     */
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