package apap.ti._5.flight_2306165660_be.service;

import java.util.List;

import apap.ti._5.flight_2306165660_be.dto.request.classFlight.AddClassFlightDTO;
import apap.ti._5.flight_2306165660_be.dto.request.classFlight.UpdateClassFlightDTO;
import apap.ti._5.flight_2306165660_be.dto.response.ClassFlightResponseDTO;
import apap.ti._5.flight_2306165660_be.model.ClassFlight;

public interface ClassFlightService {
    ClassFlightResponseDTO createClassFlight(AddClassFlightDTO addClassFlightDTO);

    List<ClassFlightResponseDTO> getAllClassFlights();

    ClassFlightResponseDTO getClassFlight(int id);

    ClassFlightResponseDTO updateClassFlight(UpdateClassFlightDTO updateClassFlightDTO);

    ClassFlightResponseDTO deleteClassFlight(int id);

    ClassFlightResponseDTO convertToClassFlightResponseDTO(ClassFlight classFlight);
}
