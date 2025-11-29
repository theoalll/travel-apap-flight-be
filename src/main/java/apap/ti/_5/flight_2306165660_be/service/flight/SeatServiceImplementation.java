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
import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class SeatServiceImplementation implements SeatService {
    private SeatRepository seatRepository;
    private PassengerRepository passengerRepository;
    private ClassFlightRepository classFlightRepository;

    /**
     * Creates a new seat given the AddSeatDTO.
     * 
     * @param addSeatDTO The AddSeatDTO containing the class flight ID and passenger ID.
     * @return SeatResponseDTO containing the created seat.
     * If the AddSeatDTO is invalid, return BAD_REQUEST (400) status.
     * If the class flight is not found, return NOT_FOUND (404) status.
     * If the seat is successfully created, return CREATED (201) status.
     */
    public SeatResponseDTO createSeat(AddSeatDTO addSeatDTO){
        int maxNumber = seatRepository.findAll().stream()
            .mapToInt(Seat::getId)
            .max()
            .orElse(0);

        Passenger passenger = null;
        boolean isBooked = false;

        UUID passengerId = addSeatDTO.getPassengerId();

        if (passengerId != null) {
            isBooked = true;
            passenger = passengerRepository.findById(passengerId).orElse(null);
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
        if (seat == null) {
            return SeatResponseDTO.builder().message("Cannot create seat. check your input.").build();
        }

        return convertToSeatResponseDTO(seatRepository.save(seat), "Seat with id " + seat.getId() + " created successfully.");
    }

    /**
     * Retrieves a list of seats for a given flight ID.
     * 
     * @param flightId The ID of the flight to retrieve seats for.
     * @param isActive (optional) - filter by seat active status (true/false).
     * @return ResponseEntity containing BaseResponseDTO with list of SeatResponseDTO.
     * If the flightId is invalid, return BAD_REQUEST (400) status.
     * If the flight is not found, return NOT_FOUND (404) status.
     */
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

    /**
     * Update a seat.
     * 
     * @param updateSeatDTO The UpdateSeatDTO containing the seat ID, class flight ID and passenger ID.
     * @return ResponseEntity containing BaseResponseDTO with SeatResponseDTO.
     * If the seat with the given id is not found, return NOT_FOUND (404) status.
     * If the class flight with the given id is not found, return NOT_FOUND (404) status.
     * If the passenger with the given id is not found, return NOT_FOUND (404) status.
     * If the seat is successfully updated, return OK (200) status.
     */
    public SeatResponseDTO updateSeat(UpdateSeatDTO updateSeatDTO){
        Seat seat = seatRepository.findById(updateSeatDTO.getId()).orElse(null);

        if (seat == null) {
            return SeatResponseDTO.builder().message("Cannot update seat. Seat with id " + updateSeatDTO.getId() + " is not found.").build();
        }

        Passenger passenger = null;
        boolean isBooked = false;

        UUID passengerId = updateSeatDTO.getPassengerId();

        if (passengerId != null) {
            passenger = passengerRepository.findById(passengerId).orElse(null);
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

        if (seat == null) {
            return SeatResponseDTO.builder().message("Cannot update seat. check your input.").build();
        }
        
        return convertToSeatResponseDTO(seatRepository.save(seat), "Seat with id " + seat.getId() + " updated successfully.");
    }

    /**
     * Deletes a seat with the given id.
     * 
     * If the seat with the given id is not found, return NOT_FOUND (404) status.
     * If the seat with the given id is already booked, return BAD_REQUEST (400) status with a message indicating that the seat is already booked.
     * If the seat is successfully deleted, return OK (200) status with a message indicating that the seat was deleted successfully.
     * 
     * @param id The ID of the seat to delete.
     * @return ResponseEntity containing BaseResponseDTO with SeatResponseDTO.
     */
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

    /**
     * Converts a Seat object into a SeatResponseDTO object.
     * 
     * If the given seat is null, returns null.
     * If the given seat is not null, returns a SeatResponseDTO object containing the seat's information.
     * 
     * @param seat The seat object to convert.
     * @param message The message to include in the response.
     * @return The converted SeatResponseDTO object.
     */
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
