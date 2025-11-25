package apap.ti._5.flight_2306165660_be.service.flight;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import apap.ti._5.flight_2306165660_be.dto.flight.request.classFlight.AddClassFlightDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.request.classFlight.UpdateClassFlightDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.request.seat.AddSeatDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.response.ClassFlightResponseDTO;
import apap.ti._5.flight_2306165660_be.model.flight.ClassFlight;
import apap.ti._5.flight_2306165660_be.model.flight.Flight;
import apap.ti._5.flight_2306165660_be.model.flight.Seat;
import apap.ti._5.flight_2306165660_be.repository.flight.ClassFlightRepository;
import apap.ti._5.flight_2306165660_be.repository.flight.FlightRepository;
import apap.ti._5.flight_2306165660_be.repository.flight.SeatRepository;

@Service
public class ClassFlightServiceImplementation implements ClassFlightService {
    private ClassFlightRepository classFlightRepository;
    private FlightRepository flightRepository;
    private SeatService seatService;
    private SeatRepository seatRepository;

    public ClassFlightServiceImplementation (
            ClassFlightRepository classFlightRepository,
            SeatRepository seatRepository,
            FlightRepository flightRepository,
            SeatService seatService
        ) {
        this.classFlightRepository = classFlightRepository;
        this.flightRepository = flightRepository;
        this.seatService = seatService;
        this.seatRepository = seatRepository;
    }

    public ClassFlightResponseDTO createClassFlight(AddClassFlightDTO addClassFlightDTO) {
        List<ClassFlight> classFlights = classFlightRepository.findAll();

        int maxNumber = classFlights.stream()
            .mapToInt(flight -> flight.getId())
            .max()
            .orElse(0);

        Flight flight = flightRepository.findById(addClassFlightDTO.getFlightId()).orElse(null);

        if (flight == null) {
            return ClassFlightResponseDTO.builder().message("Failed to create class flight. Flight registered with this class (ID: " + addClassFlightDTO.getFlightId() + ") is not found.").build();
        }

        ClassFlight classFlight = ClassFlight.builder()
            .id(maxNumber+1)
            .flight(flight)
            .classType(addClassFlightDTO.getClassType())
            .seatCapacity(addClassFlightDTO.getSeatCapacity())
            .availableSeats(addClassFlightDTO.getSeatCapacity())
            .price(addClassFlightDTO.getPrice())
            .build();
        ClassFlight classFlightSaved = classFlightRepository.save(classFlight);

        for (int i = 0; i < classFlightSaved.getSeatCapacity(); i++ ){
            AddSeatDTO seatDTO = AddSeatDTO.builder()
                                    .classflightId(classFlightSaved.getId())
                                    .passengerId(null)
                                    .build();
            seatService.createSeat(seatDTO);
        }
        
        return convertToClassFlightResponseDTO(classFlightSaved, "Class flight " + classFlightSaved.getClassType() + " with id " + classFlightSaved.getId() + " created successfully.");
    }

    public List<ClassFlightResponseDTO> getAllClassFlights() {
        List<ClassFlight> allClassFlights = classFlightRepository.findAll();

        return allClassFlights.stream()
                .map(classFlight -> convertToClassFlightResponseDTO(classFlight))
                .collect(Collectors.toList());
    }

    public ClassFlightResponseDTO getClassFlight(int id) {
        return convertToClassFlightResponseDTO(classFlightRepository.findById(id).orElse(null));
    }

    public ClassFlightResponseDTO updateClassFlight(UpdateClassFlightDTO updateClassFlightDTO) {
        ClassFlight classFlight = classFlightRepository.findById(updateClassFlightDTO.getId()).orElse(null);

        if (classFlight == null) {
            return ClassFlightResponseDTO.builder().message("Class flight with id " + updateClassFlightDTO.getFlightId() + " not found.").build();
        }

        Flight flight = flightRepository.findById(updateClassFlightDTO.getFlightId()).orElse(null);

        if (flight == null) {
            return ClassFlightResponseDTO.builder().message("Flight registered with this class (ID: " + updateClassFlightDTO.getFlightId() + ") is not found.").build();
        }

        int availableOld = classFlight.getAvailableSeats();
        int bookedOld = classFlight.getSeatCapacity()-availableOld;

        if (updateClassFlightDTO.getSeatCapacity() < bookedOld  ) {
            return ClassFlightResponseDTO.builder().message("Failed to update class flight: Seat capacity is not enough for booked seat").build();
        }

        // cek kapasitas
        int capacityOld = classFlight.getSeatCapacity();
        int capacityNew = updateClassFlightDTO.getSeatCapacity();
        int capacityDiff = capacityNew - capacityOld;

        int totalSeat = 0;
        for (ClassFlight classFlightRegistered: flight.getClasses()) {
            totalSeat += classFlightRegistered.getSeatCapacity();
        }
        totalSeat += capacityDiff;
        if (totalSeat > flight.getAirplane().getSeatCapacity()) {
            return ClassFlightResponseDTO.builder().message("Failed to update class flight: Seat capacity is exceeded airplane seat").build();
        }


        // handle cek penambahan seat capacity
        if (capacityNew >= capacityOld) {
            for (int i = 0; i < capacityNew-capacityOld; i++) {
                AddSeatDTO seatDTO = AddSeatDTO.builder()
                            .classflightId(classFlight.getId())
                            .passengerId(null)
                            .build();
                seatService.createSeat(seatDTO);
            }
        } else {
            List<Seat> allSeats = seatRepository.findByClassFlight_Id(classFlight.getId());
            int toBeDeletedQty = capacityOld - capacityNew;

            // ambil dari belakang sesuai jumlah yang mau dihapus
            if (toBeDeletedQty > 0 && allSeats.size() >= toBeDeletedQty) {
                List<Seat> deletedSeat = allSeats.subList(allSeats.size() - toBeDeletedQty, allSeats.size());

                for (Seat seat : deletedSeat) {
                    if (seat.isBooked()) {
                        return ClassFlightResponseDTO.builder()
                            .message("Failed to update class flight: There is booked seat that needs to be deleted.")
                            .build();
                    }
                }

                for (Seat seat : deletedSeat) {
                    seatRepository.delete(seat);
                }
            }
        }

        classFlight = classFlight.toBuilder()
            .id(updateClassFlightDTO.getId())
            .flight(flight)
            .classType(updateClassFlightDTO.getClassType())
            .seatCapacity(updateClassFlightDTO.getSeatCapacity())
            .availableSeats(availableOld + (capacityNew-capacityOld))
            .price(updateClassFlightDTO.getPrice())
            .build();
        
        return convertToClassFlightResponseDTO(classFlightRepository.save(classFlight), "Class flight with id " + updateClassFlightDTO.getFlightId() + " updated successfully.");

    }

    public ClassFlightResponseDTO deleteClassFlight(int id) {
        ClassFlight classFlight = classFlightRepository.findById(id).orElse(null);

        if (classFlight == null) {
            return ClassFlightResponseDTO.builder().message("Class flight with id " + id + " not found.").build();
        }

        classFlightRepository.delete(classFlight);

        return convertToClassFlightResponseDTO(classFlight, "Class flight with id " + id + " deleted successfully.");

    }

    public ClassFlightResponseDTO convertToClassFlightResponseDTO(ClassFlight classFlight) {
        return convertToClassFlightResponseDTO(classFlight, "");
    }

    private ClassFlightResponseDTO convertToClassFlightResponseDTO(ClassFlight classFlight, String message) {
        if (classFlight == null) {
            return null;
        }

        return ClassFlightResponseDTO.builder()
            .id(classFlight.getId())
            .classType(classFlight.getClassType())
            .seatCapacity(classFlight.getSeatCapacity())
            .availableSeats(classFlight.getAvailableSeats())
            .price(classFlight.getPrice())
            .message(message)
            .build();
    }
}