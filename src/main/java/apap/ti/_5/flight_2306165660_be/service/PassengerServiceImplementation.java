package apap.ti._5.flight_2306165660_be.service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import apap.ti._5.flight_2306165660_be.dto.request.passenger.AddPassangerDTO;
import apap.ti._5.flight_2306165660_be.dto.request.passenger.UpdatePassengerDTO;
import apap.ti._5.flight_2306165660_be.dto.response.PassengerResponseDTO;
import apap.ti._5.flight_2306165660_be.model.Passenger;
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
        Passenger passenger = Passenger.builder()
                            .id(UUID.randomUUID())
                            .fullName(addPassengerDTO.getFullName())
                            .birthDate(addPassengerDTO.getBirthDate())
                            .gender(addPassengerDTO.getGender())
                            .idPassport(addPassengerDTO.getIdPassport())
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

        if (passenger == null) {
            return PassengerResponseDTO.builder().message("Failed to update passenger. Passenger with id " + updatePassengerDTO.getId() + ") is not found. ").build();
        }

        passenger = passenger.toBuilder()
                            .id(UUID.randomUUID())
                            .fullName(updatePassengerDTO.getFullName())
                            .birthDate(updatePassengerDTO.getBirthDate())
                            .gender(updatePassengerDTO.getGender())
                            .idPassport(updatePassengerDTO.getIdPassport())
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

    @Override
    public PassengerResponseDTO convertToPassengerResponseDTO(Passenger passenger, String message) {
        if (passenger == null) {
            return null;
        }

        return PassengerResponseDTO.builder()
            .id(passenger.getId())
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