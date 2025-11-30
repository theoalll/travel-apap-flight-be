package apap.ti._5.flight_2306165660_be.service.flight;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.springframework.stereotype.Service;

import apap.ti._5.flight_2306165660_be.dto.flight.helper.AirportDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.request.flight.AddFlightDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.request.flight.UpdateFlightDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.response.FlightResponseDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.response.FlightScheduleReminderDTO;
import apap.ti._5.flight_2306165660_be.model.flight.Airline;
import apap.ti._5.flight_2306165660_be.model.flight.Airplane;
import apap.ti._5.flight_2306165660_be.model.flight.Booking;
import apap.ti._5.flight_2306165660_be.model.flight.Flight;
import apap.ti._5.flight_2306165660_be.model.flight.Seat;
import apap.ti._5.flight_2306165660_be.repository.flight.AirlineRepository;
import apap.ti._5.flight_2306165660_be.repository.flight.AirplaneRepository;
import apap.ti._5.flight_2306165660_be.repository.flight.BookingRepository;
import apap.ti._5.flight_2306165660_be.repository.flight.FlightRepository;
import apap.ti._5.flight_2306165660_be.repository.flight.SeatRepository;
import apap.ti._5.flight_2306165660_be.security.jwt.JwtToAuthPrincipalConverter;
import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class FlightServiceImplementation implements FlightService {
    private FlightRepository flightRepository;
    private AirlineRepository airlineRepository;
    private AirplaneRepository airplaneRepository;
    private BookingRepository bookingRepository;
    private SeatRepository seatRepository;
    private ClassFlightService classFlightService;
    private JwtToAuthPrincipalConverter jwtToAuthPrincipalConverter;

    /**
     * Create a new flight
     * 
     * @param addFlightDTO The new flight data
     * @return ResponseEntity containing BaseResponseDTO with FlightResponseDTO
     */
    @Override
    public FlightResponseDTO createFlight(AddFlightDTO addFlightDTO){
        String airlineId = addFlightDTO.getAirlineId();
        String airplaneId = addFlightDTO.getAirplaneId();

        if (airlineId == null) {
            return FlightResponseDTO.builder().message("Failed to create flight. Airline associated with this flight is not found.").build();
        }
        if (airplaneId == null) {
            return FlightResponseDTO.builder().message("Failed to create flight. Airplane associated with this flight is not found.").build();
        }


        Airline airline = airlineRepository.findById(airlineId).orElse(null);
        Airplane airplane = airplaneRepository.findById(airplaneId).orElse(null);

        if (airline == null || airplane == null) {
            return FlightResponseDTO.builder().message("Failed to create flight. Airplane associated with this flight is not found.").build();
        }

        // Cek airplane aktif/tidak
        if (airplane.isDeleted()) {
            return FlightResponseDTO.builder().message("Failed to create flight. Airplane associated with this flight " + airplane.getId() + " is inactive/deleted.").build();
        }

        // cek jam keberangkatan
        LocalDateTime depart = addFlightDTO.getDepartureTime();
        LocalDateTime arrive = addFlightDTO.getArrivalTime();
        if (!arrive.isAfter(depart)) {
            return FlightResponseDTO.builder()
                .message("Failed to create flight. Departure time must be before arrival time.")
                .build();
        }
        if (depart.isBefore(LocalDateTime.now())) {
            return FlightResponseDTO.builder().message("Failed to create flight. Departure time must be in the future.").build();
        }

        // cek airport
        String originAirportId = addFlightDTO.getOriginAirportCode();
        String destinationAirportId = addFlightDTO.getDestinationAirportCode();
        if (addFlightDTO.getOriginAirportCode() == null || addFlightDTO.getDestinationAirportCode() == null) {
            return FlightResponseDTO.builder()
                .message("Failed to create flight. Airport code cannot be null.")
                .build();
        }
        if (originAirportId.equals(destinationAirportId)) {
            return FlightResponseDTO.builder()
                .message("Failed to create flight. Origin must be different than destination airport.")
                .build();
        }

        // Cek apakah airplane sedang dipakai
        List<Flight> flightsInTime = flightRepository.findByDepartureTimeBetween(depart, arrive);
        for (Flight flight: flightsInTime) {
            if (flight.getAirplane().getId().equals(addFlightDTO.getAirplaneId())) {
                return FlightResponseDTO.builder().message("Failed to create flight. Airplane " + airplane.getId() + " is used for flight " + flight.getId() + " or the same time.").build();
            }
        }

        // cek jam keberangkatan
        List<Flight> flights = flightRepository.findByIdStartingWith(addFlightDTO.getAirplaneId());
        int maxNumber = flights.stream()
            .filter(f -> f != null && f.getId() != null && f.getId().split("-").length == 3)
            .mapToInt(f -> Integer.parseInt(f.getId().split("-")[2]))
            .max()
            .orElse(0);

        String newFlightCode = String.format(addFlightDTO.getAirplaneId()+"-%03d", maxNumber + 1);

        AirportDTO origin = AirportDTO.builder()
                                .name(addFlightDTO.getOriginAirportName())
                                .code(addFlightDTO.getOriginAirportCode())
                                .city(addFlightDTO.getOriginAirportCity())
                                .country(addFlightDTO.getOriginAirportCountry())
                                .build();
        AirportDTO destination = AirportDTO.builder()
                                .name(addFlightDTO.getDestinationAirportName())
                                .code(addFlightDTO.getDestinationAirportCode())
                                .city(addFlightDTO.getDestinationAirportCity())
                                .country(addFlightDTO.getDestinationAirportCountry())
                                .build();

        Flight flight = Flight.builder()
            .id(newFlightCode)
            .airline(airline)
            .airplane(airplane)
            .originAirport(origin)
            .destinationAirport(destination)
            .departureTime(addFlightDTO.getDepartureTime())
            .arrivalTime(addFlightDTO.getArrivalTime())
            .terminal(addFlightDTO.getTerminal())
            .gate(addFlightDTO.getGate())
            .baggageAllowance(addFlightDTO.getBaggageAllowance())
            .facilities(addFlightDTO.getFacilities())
            .status(addFlightDTO.getStatus())
            .classes(new ArrayList<>())
            .build();

        if (flight == null) {
            return FlightResponseDTO.builder().message("Failed to create flight.").build();
        }
        
        return convertToFlightResponseDTO(flightRepository.save(flight));
    }

    @Override
    public List<FlightResponseDTO> getAllFlights(
            String originAirport,
            String destinationAirport,
            String airline,
            String status,
            String isInactive,
            String keyword
    ) {
        List<Flight> flights = flightRepository.findAll();
        Stream<Flight> flightStream = flights.stream();

        if (originAirport != null && !originAirport.isEmpty()) {
            flightStream = flightStream.filter(f -> f.getOriginAirport().getCode().equalsIgnoreCase(originAirport));
        }

        if (destinationAirport != null && !destinationAirport.isEmpty()) {
            flightStream = flightStream.filter(f -> f.getDestinationAirport().getCode().equalsIgnoreCase(destinationAirport));
        }

        if (airline != null && !airline.isEmpty()) {
            flightStream = flightStream.filter(f ->
                    f.getAirline().getName().toLowerCase().contains(airline.toLowerCase()) ||
                    f.getAirline().getId().toLowerCase().contains(airline.toLowerCase())
            );
        }

        if (status != null && !status.isEmpty()) {
            try {
                int statusInt = Integer.parseInt(status);
                flightStream = flightStream.filter(f -> f.getStatus() == statusInt);
            } catch (NumberFormatException e) {
                // biarin aja kalau status bukan angka
            }
        }

        if (!"true".equalsIgnoreCase(isInactive)) {
            flightStream = flightStream.filter(f -> !f.isDeleted());
        }


        if (keyword != null && !keyword.isEmpty()) {
            String lowerKeyword = keyword.toLowerCase();
            flightStream = flightStream.filter(f ->
                    f.getId().toLowerCase().contains(lowerKeyword) ||
                    f.getAirline().getName().toLowerCase().contains(lowerKeyword)
            );
        }

        return flightStream
            .sorted(Comparator.comparing(Flight::getDepartureTime))
            .map(this::convertToFlightResponseDTO)
            .toList();
    }

    /**
     * Retrieves a flight with the given id from the database.
     * 
     * @param id the id of the flight to retrieve
     * @return A FlightResponseDTO object containing the flight, or null if not found.
     * If the flight is not found, return NOT_FOUND (404) status.
     * If the flight is inactive, return BAD_REQUEST (400) status.
    */
    @Override
    public FlightResponseDTO getFlight(String id) {
        if (id == null) {
            return FlightResponseDTO.builder()
                    .message("Failed to get flight. Flight id cannot be null.")
                    .build();
        }
        
        Flight flight = flightRepository.findById(id).orElse(null);
        if (flight == null) {
            return FlightResponseDTO.builder()
                    .message("Failed to get flight. Flight with id " + id + " is not found.")
                    .build();
        }

        LocalDateTime now = LocalDateTime.now(ZoneId.of("Asia/Jakarta"));

        if (flight.getStatus() == 4 && now.isAfter(flight.getDepartureTime()) && now.isBefore(flight.getArrivalTime())) {
            // delayed -> in flight
            flight.setStatus(2);
            flightRepository.save(flight);
        } else if (flight.getStatus() == 1 && now.isAfter(flight.getDepartureTime()) && now.isBefore(flight.getArrivalTime())) {
            // scheduled -> in flight
            flight.setStatus(2);
            flightRepository.save(flight);
        } else if (flight.getStatus() == 2 && now.isAfter(flight.getArrivalTime())) {
            // in flight -> finished
            flight.setStatus(3);
            flightRepository.save(flight);
        }

        return convertToFlightResponseDTO(flight);
    }


    /**
     * Update a flight.
     * 
     * @param updateFlightDTO The updated flight data.
     * @return ResponseEntity containing BaseResponseDTO with FlightResponseDTO.
     * If the flight is not found, return NOT_FOUND (404) status.
     * If the flight is inactive, return BAD_REQUEST (400) status.
     */
    @Override
    public FlightResponseDTO updateFlight(UpdateFlightDTO updateFlightDTO){
        String flightId = updateFlightDTO.getId();

        if (flightId == null) {
            return FlightResponseDTO.builder().message("Failed to update flight. Flight id cannot be null.").build();
        }
        
        Flight flight = flightRepository.findById(flightId).orElse(null);

        if (flight == null) {
            return FlightResponseDTO.builder().message("Failed to update flight. Flight " + flightId + " is not found.").build();
        }

        if (!(flight.getStatus() == 1 || flight.getStatus() == 4)) {
            return FlightResponseDTO.builder().message("Failed to update flight. Flight " + flightId + " is not scheduled/delayed.").build();
        }

        if (flight.isDeleted()) {
            return FlightResponseDTO.builder().message("Failed to update flight. Flight " + flightId + " is deleted/cancelled.").build();
        }

        if (updateFlightDTO.getDepartureTime().isAfter(updateFlightDTO.getArrivalTime()) || updateFlightDTO.getDepartureTime().isEqual(updateFlightDTO.getArrivalTime())) {
            return FlightResponseDTO.builder().message("Failed to update flight. Departure time must be before arrival time.").build();
        }
        
        LocalDateTime now = LocalDateTime.now(ZoneId.of("Asia/Jakarta"));
        LocalDateTime departureOld = flight.getDepartureTime();
        LocalDateTime departureNew = updateFlightDTO.getDepartureTime();
        LocalDateTime arrivalNew = updateFlightDTO.getArrivalTime();

        // handle ubah status delayed
        if (flight.getStatus() == 1 && departureNew.isAfter(departureOld)) {
            flight.setStatus(4);
        }

        // handle ubah status in flight
        boolean flightIsScheduledOrDelayed = flight.getStatus() == 1 || flight.getStatus() == 4;
        boolean nowIsAfterDepartureTime = now.isAfter(departureNew) || now.isEqual(departureNew);
        boolean isNowBeforeArrivalTime = now.isBefore(arrivalNew);
        
        if (flightIsScheduledOrDelayed && nowIsAfterDepartureTime && isNowBeforeArrivalTime) {
            flight.setStatus(2);
        }

        // handle ubah status finished
        boolean flightIsInFlight = flight.getStatus() == 2;
        boolean flightWasScheduledOrDelayed = flight.getStatus() == 1 || flight.getStatus() == 4;
        
        boolean nowIsAfterArrivalTime = now.isAfter(arrivalNew) || now.isEqual(arrivalNew);
        
        if ((flightIsInFlight || flightWasScheduledOrDelayed) && nowIsAfterArrivalTime) {
            flight.setStatus(3);
        }  

        flight = flight.toBuilder()
            .id(updateFlightDTO.getId())
            .departureTime(updateFlightDTO.getDepartureTime())
            .arrivalTime(updateFlightDTO.getArrivalTime())
            .terminal(updateFlightDTO.getTerminal())
            .gate(updateFlightDTO.getGate())
            .baggageAllowance(updateFlightDTO.getBaggageAllowance())
            .facilities(updateFlightDTO.getFacilities())
            .status(flight.getStatus()) // Status yang sudah diupdate logika di atas
            .build();

        if (flight == null) {
            return FlightResponseDTO.builder().message("Failed to update flight. Check your input.").build();
        }

        return convertToFlightResponseDTO(flightRepository.save(flight));
    }

    /**
     * Delete a flight.
     * 
     * @param id The ID of the flight to be deleted.
     * @return ResponseEntity containing BaseResponseDTO with FlightResponseDTO.
     * If the flight is not found, return NOT_FOUND (404) status.
     * If the flight is inactive, return BAD_REQUEST (400) status.
     */
    @Override
    public FlightResponseDTO deleteFlight(String id){
        if (id == null) {
            return FlightResponseDTO.builder().message("Failed to delete flight. Flight id cannot be null.").build();
        }
        
        Flight flight = flightRepository.findById(id).orElse(null);

        if (flight == null) {
            return FlightResponseDTO.builder().message("Failed to delete flight. Flight " + id + " is not found.").build();
        }

        // handle validasi status penerbangan
        if (!(flight.getStatus() == 1 | flight.getStatus() == 4)) {
            return FlightResponseDTO.builder().message("Failed to delete flight. Flight status is not scheduled/delayed.").build();
        }

        // validasi booking
        List<Booking> bookings = bookingRepository.findByFlight_Id(id);
        for(Booking booking: bookings) {
            if (booking.getStatus() == 1 | booking.getStatus() == 4) {
                return FlightResponseDTO.builder().message("Failed to delete flight. There is still active booking with status paid or rescheduled.").build();
            }
        }
        for(Booking booking: bookings) {
            if (booking.getStatus() == 2) {
                booking.setStatus(3);
                bookingRepository.save(booking);
            }
        }

        // validasi airline
        if (flight.getAirplane().isDeleted()) {
            return FlightResponseDTO.builder().message("Failed to delete flight. Airplane associated with this flight (" + flight.getAirplane().getId() + ") is inactive/deleted.").build();
        }

        // validasi kursi
        List<Seat> seats = seatRepository.findByClassFlight_Flight_Id(id);
        for (Seat seat: seats) {
            seat.setBooked(false);
            seat.setPassenger(null);
            seatRepository.save(seat);
        }

        // handle ubah status
        flight.setStatus(5);
        flight.setDeleted(true);
        flightRepository.save(flight);

        return convertToFlightResponseDTO(flight);
    }

    @Override
    public List<FlightResponseDTO> getByAirplane(String airplaneId){
        List<Flight> flights = flightRepository.findByAirplane_Id(airplaneId);

        return flights.stream()
                .map(flight -> convertToFlightResponseDTO(flight))
                .collect(Collectors.toList());
    }

    @Override
    public int getActiveFlightTodayQty() {
        LocalDate today = LocalDate.now();
        LocalDateTime startOfDay = today.atStartOfDay();
        LocalDateTime endOfDay = today.atTime(LocalTime.MAX);

        List<Flight> activeFlights = flightRepository.findByDepartureTimeBetweenAndIsDeletedAndStatusIn(startOfDay, endOfDay, false, List.of(1,2));

        return activeFlights.size();
    }

    @Override
    public List<FlightScheduleReminderDTO> getFlightReminder(Integer interval, UUID customerId) {
        LocalDateTime now = LocalDateTime.now(ZoneId.of("Asia/Jakarta"));

        System.out.println("Localdatetime now : " + now);

        int intervalComputed = interval;
        
        if (interval < 0) {
            intervalComputed = 3;
        }
        LocalDateTime targetTime = now.plusHours(intervalComputed);

        List<Flight> flights = flightRepository.findByDepartureTimeBetweenAndIsDeletedAndStatusIn(now, targetTime, false, List.of(1,4));

        if (customerId != null) {
            String customerEmail = jwtToAuthPrincipalConverter.getAuthenticatedPrincipal().getEmail();
            flights = flights.stream()
                .filter(flight -> {
                    List<Booking> bookings = bookingRepository.findByFlight_Id(flight.getId());
                    return bookings.stream()
                        .anyMatch(booking -> booking.getEmail() != null && booking.getEmail().equals(customerEmail) && (booking.getStatus() == 1));
                })
                .toList();
        }

        List<FlightScheduleReminderDTO> reminders = flights.stream()
            .map(flight -> FlightScheduleReminderDTO.builder()
                .flightNumber(flight.getId())
                .airlineName(flight.getAirline().getName())
                .origin(flight.getOriginAirport().getCode())
                .destination(flight.getDestinationAirport().getCode())
                .departureTime(flight.getDepartureTime())
                .remainingTime(flight.getDepartureTime().minusHours(now.getHour()).minusMinutes(now.getMinute()).minusSeconds(now.getSecond()))
                .totalPaidBookings(bookingRepository.countByFlight_IdAndStatus(flight.getId(), 1))
                .totalUnpaidBookings(bookingRepository.countByFlight_IdAndStatus(flight.getId(), 2))
                .status(flight.getStatus())
                .build())
            .collect(Collectors.toList());
        reminders.sort(Comparator.comparing(FlightScheduleReminderDTO::getRemainingTime));

        return reminders;
    }

    private FlightResponseDTO convertToFlightResponseDTO(Flight flight) {
        return convertToFlightResponseDTO(flight, "");
    }

    private FlightResponseDTO convertToFlightResponseDTO(Flight flight, String message) {
        if (flight == null) {
            return null;
        }

        int status = flight.getStatus();
        String statusInString;

        LocalDateTime now = LocalDateTime.now(ZoneId.of("Asia/Jakarta"));
        LocalDateTime departure = flight.getDepartureTime();
        LocalDateTime arrival = flight.getArrivalTime();

        switch (status) {
            case 1:
                if (now.isAfter(departure) && now.isBefore(arrival)) {
                    flight.setStatus(2);
                    flightRepository.save(flight);
                    statusInString = "In Flight";
                }
                statusInString = "Scheduled";
                break;
            case 2:
                if (now.isAfter(arrival)) {
                    flight.setStatus(3);
                    flightRepository.save(flight);
                    statusInString = "Finished";
                }
                statusInString = "In Flight";
                break;
            case 3:
                statusInString = "Finished";
                break;
            case 4:
                if (now.isAfter(departure) && now.isBefore(arrival)) {
                    flight.setStatus(2);
                    flightRepository.save(flight);
                    statusInString = "In Flight";
                }
                statusInString = "Delayed";
                break;
            case 5:
                statusInString = "Cancelled";
                break;
            default:
                statusInString = "Undefined";
                break;
        }

        return FlightResponseDTO.builder()
            .flightNumber(flight.getId())
            .airlineId(flight.getAirline().getId())
            .airlineName(flight.getAirline().getName())
            .airplaneId(flight.getAirplane().getId())
            .airplaneModel(flight.getAirplane().getModel())
            .originAirport(flight.getOriginAirport())
            .destinationAirport(flight.getDestinationAirport())
            .departureTime(flight.getDepartureTime())
            .arrivalTime(flight.getArrivalTime())
            .terminal(flight.getTerminal())
            .gate(flight.getGate())
            .baggageAllowance(flight.getBaggageAllowance())
            .facilities(flight.getFacilities())
            .status(statusInString)
            .classes(flight.getClasses().stream().map(cf -> classFlightService.convertToClassFlightResponseDTO(cf)).toList())
            .createdAt(flight.getCreatedAt())
            .updatedAt(flight.getUpdatedAt())
            .inactive(flight.isDeleted())
            .message(message)
            .build();
    }

}

