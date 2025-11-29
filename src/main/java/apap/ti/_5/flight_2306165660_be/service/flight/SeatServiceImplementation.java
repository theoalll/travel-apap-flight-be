package apap.ti._5.flight_2306165660_be.service.flight;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import apap.ti._5.flight_2306165660_be.dto.flight.request.seat.AddSeatDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.request.seat.UpdateSeatDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.response.SeatResponseDTO;
import apap.ti._5.flight_2306165660_be.model.flight.ClassFlight;
import apap.ti._5.flight_2306165660_be.model.flight.Passenger;
import apap.ti._5.flight_2306165660_be.model.flight.Seat;
import apap.ti._5.flight_2306165660_be.repository.flight.ClassFlightRepository;
import apap.ti._5.flight_2306165660_be.repository.flight.PassengerRepository;
import apap.ti._5.flight_2306165660_be.repository.flight.SeatRepository;

@Service
public class SeatServiceImplementation implements SeatService {
    private SeatRepository seatRepository;
    private PassengerRepository passengerRepository;
    private ClassFlightRepository classFlightRepository;

    public SeatServiceImplementation(
            SeatRepository seatRepository, 
            PassengerRepository passengerRepository,
            ClassFlightRepository classFlightRepository
        ) {
        this.seatRepository = seatRepository;
        this.passengerRepository = passengerRepository;
        this.classFlightRepository = classFlightRepository;
    }

    public SeatResponseDTO createSeat(AddSeatDTO addSeatDTO){
        int maxNumber = seatRepository.findAll().stream()
            .mapToInt(Seat::getId)
            .max()
            .orElse(0);

        Passenger passenger = null;
        boolean isBooked = false;

        if (addSeatDTO.getPassengerId() != null) {
            isBooked = true;
            passenger = passengerRepository.findById(addSeatDTO.getPassengerId()).orElse(null);
        }

        ClassFlight classFlight = classFlightRepository.findById(addSeatDTO.getClassflightId()).orElse(null);

        if(classFlight == null) {
            return SeatResponseDTO.builder().message("Cannot create seat. Class flight registered with this seat (" + addSeatDTO.getClassflightId() + ") not found.").build();
        }

        Seat seat = null;

        switch (classFlight.getClassType()) {
            case "Economy":
                List<Seat> economySeats = seatRepository.findBySeatCodeStartingWithAndClassFlight_Flight_Id(classFlight.getFlight().getId() + "-EC", classFlight.getFlight().getId());

                int maxNumberEconomy = economySeats.stream()
                    .mapToInt(ecoSeat -> Integer.parseInt(ecoSeat.getSeatCode().substring(ecoSeat.getSeatCode().length()-3)))
                    .max()
                    .orElse(0);

                seat = Seat.builder()
                    .id((maxNumber+1))
                    .classFlight(classFlight)
                    .passenger(passenger)
                    .seatCode(classFlight.getFlight().getId() + "-EC" + String.format("%03d", maxNumberEconomy+1))
                    .isBooked(isBooked)
                    .build();
                break;
            case "Business":
                List<Seat> businessSeats = seatRepository.findBySeatCodeStartingWithAndClassFlight_Flight_Id(classFlight.getFlight().getId() + "-BU", classFlight.getFlight().getId());

                int maxNumberBusiness = businessSeats.stream()
                    .mapToInt(buSeat -> Integer.parseInt(buSeat.getSeatCode().substring(buSeat.getSeatCode().length()-3)))
                    .max()
                    .orElse(0);

                seat = Seat.builder()
                    .id((maxNumber+1))
                    .classFlight(classFlight)
                    .passenger(passenger)
                    .seatCode(classFlight.getFlight().getId() + "-BU" + String.format("%03d", maxNumberBusiness+1))
                    .isBooked(isBooked)
                    .build();
                break;
            case "First":
                List<Seat> firstSeats = seatRepository.findBySeatCodeStartingWithAndClassFlight_Flight_Id(classFlight.getFlight().getId() + "-FI", classFlight.getFlight().getId());

                int maxNumberFirst = firstSeats.stream()
                    .mapToInt(firstSeat -> Integer.parseInt(firstSeat.getSeatCode().substring(firstSeat.getSeatCode().length()-3)))
                    .max()
                    .orElse(0);

                seat = Seat.builder()
                    .id((maxNumber+1))
                    .classFlight(classFlight)
                    .passenger(passenger)
                    .seatCode(classFlight.getFlight().getId() + "-FI" + String.format("%03d", maxNumberFirst+1))
                    .isBooked(isBooked)
                    .build();
                break;
            default:
                break;
        }

        return convertToSeatResponseDTO(seatRepository.save(seat), "Seat with id " + seat.getId() + " created successfully.");
    }

    public List<SeatResponseDTO> getSeatsAtFlight(String flightId, String isActive){
        List<Seat> allSeats = seatRepository.findByClassFlight_Flight_Id(flightId);

        if (isActive != null) {
            if(isActive.equals("true")) {
                return allSeats.stream()
                .filter(seat -> !seat.isBooked())
                .map(seat -> convertToSeatResponseDTO(seat))
                .collect(Collectors.toList());
            }
        }
        return allSeats.stream()
                .map(seat -> convertToSeatResponseDTO(seat))
                .collect(Collectors.toList());
    }

    public SeatResponseDTO getSeat(int id){
        return(convertToSeatResponseDTO(seatRepository.findById(id).orElse(null)));
    }

    public SeatResponseDTO updateSeat(UpdateSeatDTO updateSeatDTO){
        Seat seat = seatRepository.findById(updateSeatDTO.getId()).orElse(null);

        if (seat == null) {
            return SeatResponseDTO.builder().message("Cannot update seat. Seat with id " + updateSeatDTO.getId() + " is not found.").build();
        }

        Passenger passenger = null;
        boolean isBooked = false;

        if (updateSeatDTO.getPassengerId() != null) {
            passenger = passengerRepository.findById(updateSeatDTO.getPassengerId()).orElse(null);
            isBooked = true;
        } else {
            passenger = null;
            isBooked = false;
        }


        ClassFlight classFlight = classFlightRepository.findById(updateSeatDTO.getClassflightId()).orElse(null);
        if (classFlight == null) {
            return SeatResponseDTO.builder().message("Cannot update seat. Class flight registered with this seat (" + updateSeatDTO.getClassflightId() + ") not found.").build();
        }

        seat = seat.toBuilder()
            .classFlight(classFlight)
            .passenger(passenger)
            .isBooked(isBooked)
            .build();
        
        return convertToSeatResponseDTO(seatRepository.save(seat), "Seat with id " + seat.getId() + " updated successfully.");
    }

    public SeatResponseDTO deleteSeat(int id){
        Seat seat = seatRepository.findById(id).orElse(null);

        if (seat == null) {
            return SeatResponseDTO.builder().message("Seat with id " + id + " is not found.").build();
        }

        if (seat.getPassenger() != null) {
            return SeatResponseDTO.builder().message("Failed to delete seat: Seat with id " + id + " is already booked.").build();
        }

        seatRepository.delete(seat);

        return convertToSeatResponseDTO(seat, "Seat with id " + seat.getId() + " deleted successfully.");
    }

    private SeatResponseDTO convertToSeatResponseDTO(Seat seat) {
        return convertToSeatResponseDTO(seat, "");
    }

    private SeatResponseDTO convertToSeatResponseDTO(Seat seat, String message) {
        if (seat == null) {
            return null;
        }

        UUID passengerId = null;

        if(seat.getPassenger() != null) {
            passengerId = seat.getPassenger().getId();
        }

        return SeatResponseDTO.builder()
            .id(seat.getId())
            .classFlightId(seat.getClassFlight().getId())
            .passengerId(passengerId)
            .seatCode(seat.getSeatCode())
            .isBooked(seat.isBooked())
            .createdAt(seat.getCreatedAt())
            .updatedAt(seat.getUpdatedAt())
            .message(message)
            .build();
    }
}
