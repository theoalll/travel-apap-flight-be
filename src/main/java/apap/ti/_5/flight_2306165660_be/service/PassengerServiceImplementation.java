package apap.ti._5.flight_2306165660_be.service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import apap.ti._5.flight_2306165660_be.dto.request.passenger.AddPassangerDTO;
import apap.ti._5.flight_2306165660_be.dto.request.passenger.UpdatePassengerDTO;
import apap.ti._5.flight_2306165660_be.dto.response.PassengerResponseDTO;
import apap.ti._5.flight_2306165660_be.model.Booking;
import apap.ti._5.flight_2306165660_be.model.Passenger;
import apap.ti._5.flight_2306165660_be.model.Seat;
import apap.ti._5.flight_2306165660_be.repository.BookingRepository;
import apap.ti._5.flight_2306165660_be.repository.PassengerRepository;
import apap.ti._5.flight_2306165660_be.repository.SeatRepository;

@Service
public class PassengerServiceImplementation implements PassengerService {
    private PassengerRepository passengerRepository;
    private BookingRepository bookingRepository;
    private SeatRepository seatRepository;

    public PassengerServiceImplementation(
            PassengerRepository passengerRepository,
            BookingRepository bookingRepository,
            SeatRepository seatRepository
        ) {
        this.passengerRepository = passengerRepository;
        this.bookingRepository = bookingRepository;
        this.seatRepository = seatRepository;
    }

    public PassengerResponseDTO createPassenger(AddPassangerDTO addPassengerDTO){
        Booking booking = bookingRepository.findById(addPassengerDTO.getBookingId()).orElse(null);

        if (booking == null) {
            return PassengerResponseDTO.builder().message("Failed to create passenger. Booking associated with this passenger (" + addPassengerDTO.getBookingId() + ") is not found. ").build();
        }

        if (addPassengerDTO.getSeatListId().size()<=0) {
            return PassengerResponseDTO.builder().message("Failed to create passenger. Some seat must be selected. ").build();
        }

        List<Seat> seatSelected = new ArrayList<>();
        for (int seatId: addPassengerDTO.getSeatListId()) {
            Seat seat = seatRepository.findById(seatId).orElse(null);
            if (seat == null) {
                return PassengerResponseDTO.builder().message("Failed to create passenger. Seat associated with this passenger (" + seatId + ") is not found. ").build();
            } else {
                seatSelected.add(seat);
            }
        }

        Passenger passenger = Passenger.builder()
                            .id(UUID.randomUUID())
                            .booking(booking)
                            .fullName(addPassengerDTO.getFullName())
                            .birthDate(addPassengerDTO.getBirthDate())
                            .gender(addPassengerDTO.getGender())
                            .idPassport(addPassengerDTO.getIdPassport())
                            .seatList(seatSelected)
                            .build();
        
        return(convertToPassengerResponseDTO(passengerRepository.save(passenger), "Passenger with id " + passenger.getId() + " created successfully."));
    }

    public List<PassengerResponseDTO> getAllPassengers(){
        List<Passenger> passengers = passengerRepository.findAll();

        return passengers.stream()
                .map(passenger -> convertToPassengerResponseDTO(passenger))
                .collect(Collectors.toList());
    }

    public PassengerResponseDTO getPassenger(UUID id){
        Passenger passenger = passengerRepository.findById(id).orElse(null);

        if (passenger == null) {
            return PassengerResponseDTO.builder().message("Failed to find passenger. Passenger with id " + id + " not found.").build();
        }

        return convertToPassengerResponseDTO(passenger);
    }

    public PassengerResponseDTO updatePassenger(UpdatePassengerDTO updatePassengerDTO){
        Passenger passenger = passengerRepository.findById(updatePassengerDTO.getId()).orElse(null);
        Booking booking = bookingRepository.findById(updatePassengerDTO.getBookingId()).orElse(null);

        if (passenger == null) {
            return PassengerResponseDTO.builder().message("Failed to update passenger. Passenger with id " + updatePassengerDTO.getId() + ") is not found. ").build();
        }

        if (booking == null) {
            return PassengerResponseDTO.builder().message("Failed to update passenger. Booking associated with this passenger (" + updatePassengerDTO.getBookingId() + ") is not found. ").build();
        }

        if (updatePassengerDTO.getSeatListId().size()<=0) {
            return PassengerResponseDTO.builder().message("Failed to update passenger. Some seat must be selected. ").build();
        }

        List<Seat> seatSelected = new ArrayList<>();
        for (int seatId: updatePassengerDTO.getSeatListId()) {
            Seat seat = seatRepository.findById(seatId).orElse(null);
            if (seat == null) {
                return PassengerResponseDTO.builder().message("Failed to update passenger. Seat associated with this passenger (" + seatId + ") is not found. ").build();
            } else {
                seatSelected.add(seat);
            }
        }

        passenger = passenger.toBuilder()
                            .id(UUID.randomUUID())
                            .booking(booking)
                            .fullName(updatePassengerDTO.getFullName())
                            .birthDate(updatePassengerDTO.getBirthDate())
                            .gender(updatePassengerDTO.getGender())
                            .idPassport(updatePassengerDTO.getIdPassport())
                            .seatList(seatSelected)
                            .build();
        
        return(convertToPassengerResponseDTO(passengerRepository.save(passenger), "Passenger with id " + passenger.getId() + " updated successfully."));
    }

    public PassengerResponseDTO deletePassenger(UUID id){
        Passenger passenger = passengerRepository.findById(id).orElse(null);

        if (passenger == null) {
            return PassengerResponseDTO.builder().message("Failed to delete passenger. Passenger with id " + id + ") is not found. ").build();
        }

        passengerRepository.delete(passenger);

        return(convertToPassengerResponseDTO(passenger, "Passenger with id " + passenger.getId() + " deleted successfully."));
    }

    private PassengerResponseDTO convertToPassengerResponseDTO(Passenger passenger) {
        return convertToPassengerResponseDTO(passenger, "");
    }

    private PassengerResponseDTO convertToPassengerResponseDTO(Passenger passenger, String message) {
        if (passenger == null) {
            return null;
        }

        return PassengerResponseDTO.builder()
            .id(passenger.getId())
            .bookingId(passenger.getBooking().getId())
            .fullName(passenger.getFullName())
            .birthDate(passenger.getBirthDate())
            .gender(passenger.getGender())
            .idPassport(passenger.getIdPassport())
            .listSeatId(passenger.getSeatList().stream().map(p -> p.getId()).toList())
            .listSeatCode(passenger.getSeatList().stream().map(p -> p.getSeatCode()).toList())
            .createdAt(passenger.getCreatedAt())
            .updatedAt(passenger.getUpdatedAt())
            .message(message)
            .build();
    }
}