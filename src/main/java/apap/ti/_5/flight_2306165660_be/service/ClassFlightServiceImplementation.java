package apap.ti._5.flight_2306165660_be.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import apap.ti._5.flight_2306165660_be.dto.request.classFlight.AddClassFlightDTO;
import apap.ti._5.flight_2306165660_be.dto.request.classFlight.UpdateClassFlightDTO;
import apap.ti._5.flight_2306165660_be.dto.request.seat.AddSeatDTO;
import apap.ti._5.flight_2306165660_be.dto.response.ClassFlightResponseDTO;
import apap.ti._5.flight_2306165660_be.model.ClassFlight;
import apap.ti._5.flight_2306165660_be.model.Flight;
import apap.ti._5.flight_2306165660_be.repository.ClassFlightRepository;
import apap.ti._5.flight_2306165660_be.repository.FlightRepository;

@Service
public class ClassFlightServiceImplementation implements ClassFlightService {
    private ClassFlightRepository classFlightRepository;
    private FlightRepository flightRepository;
    private SeatService seatService;

    public ClassFlightServiceImplementation (
            ClassFlightRepository classFlightRepository,
            FlightRepository flightRepository,
            SeatService seatService
        ) {
        this.classFlightRepository = classFlightRepository;
        this.flightRepository = flightRepository;
        this.seatService = seatService;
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

        // cek jumlah kursi
        if (addClassFlightDTO.getSeatCapacity() < addClassFlightDTO.getAvailableSeats()) {
            return ClassFlightResponseDTO.builder().message("Failed to create class flight. Available seat must be less than seat capacity.").build();
        }
        
        ClassFlight classFlight = ClassFlight.builder()
            .id(maxNumber+1)
            .flight(flight)
            .classType(addClassFlightDTO.getClassType())
            .seatCapacity(addClassFlightDTO.getSeatCapacity())
            .availableSeats(addClassFlightDTO.getAvailableSeats())
            .price(addClassFlightDTO.getPrice())
            .build();
        
        return convertToClassFlightResponseDTO(classFlightRepository.save(classFlight), "Class flight with id " + addClassFlightDTO.getFlightId() + " created successfully.");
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

        // handle cek penambahan seat capacity
        int capacityOld = classFlight.getSeatCapacity();
        int capacityNew = updateClassFlightDTO.getSeatCapacity();
        if (capacityNew > capacityOld) {
            for (int i = 0; i < capacityOld-capacityNew; i++) {
                AddSeatDTO seatDTO = AddSeatDTO.builder()
                            .classflightId(classFlight.getId())
                            .passengerId(null)
                            .build();
                seatService.createSeat(seatDTO);
            }
        }

        classFlight = classFlight.toBuilder()
            .id(updateClassFlightDTO.getId())
            .flight(flight)
            .classType(updateClassFlightDTO.getClassType())
            .seatCapacity(updateClassFlightDTO.getSeatCapacity())
            .availableSeats(updateClassFlightDTO.getAvailableSeats())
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

    private ClassFlightResponseDTO convertToClassFlightResponseDTO(ClassFlight classFlight) {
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