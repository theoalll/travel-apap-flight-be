package apap.ti._5.flight_2306165660_be.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import apap.ti._5.flight_2306165660_be.dto.request.airplane.AddUpdateAirplaneDTO;
import apap.ti._5.flight_2306165660_be.dto.response.AirplaneResponseDTO;
import apap.ti._5.flight_2306165660_be.model.Airline;
import apap.ti._5.flight_2306165660_be.model.Airplane;
import apap.ti._5.flight_2306165660_be.repository.AirlineRepository;
import apap.ti._5.flight_2306165660_be.repository.AirplaneRepository;

@Service
public class AirplaneServiceImplementation implements AirplaneService {
    private AirplaneRepository airplaneRepository;
    private AirlineRepository airlineRepository;

    public AirplaneServiceImplementation(AirplaneRepository airplaneRepository, AirlineRepository airlineRepository) {
        this.airplaneRepository = airplaneRepository;
        this.airlineRepository = airlineRepository;
    }

    @Override
    public AirplaneResponseDTO createAirplane(AddUpdateAirplaneDTO addAirplaneDTO){
        if(airplaneRepository.existsById(addAirplaneDTO.getId())) return null;

        Airline airline = airlineRepository.findById(addAirplaneDTO.getAirlineId()).orElse(null);
        if (airline == null) return null;
        
        Airplane airplane = Airplane.builder()
            .id(addAirplaneDTO.getId())
            .airline(airline)
            .model(addAirplaneDTO.getModel())
            .seatCapacity(addAirplaneDTO.getSeatCapacity())
            .manufactureYear(addAirplaneDTO.getManufactureYear())
            .build();
        
        return convertToAirplaneResponseDTO(airplaneRepository.save(airplane));
    }

    @Override
    public List<AirplaneResponseDTO> getAllAirplanes(){
        List<Airplane> allAirplanes = airplaneRepository.findAll();

        return allAirplanes.stream()
                .map(airplane -> convertToAirplaneResponseDTO(airplane))
                .collect(Collectors.toList());
    }

    @Override
    public AirplaneResponseDTO getAirplane(String id){
        return convertToAirplaneResponseDTO(airplaneRepository.findById(id).orElse(null));
    }

    @Override
    public AirplaneResponseDTO updateAirplane(AddUpdateAirplaneDTO updateAirplaneDTO){
        Airplane airplane = airplaneRepository.findById(updateAirplaneDTO.getId()).orElse(null);
        Airline airline = airlineRepository.findById(updateAirplaneDTO.getAirlineId()).orElse(null);

        if (airplane == null || airline == null) {
            return null;
        }

        airplane = airplane.toBuilder()
            .id(updateAirplaneDTO.getId())
            .airline(airline)
            .model(updateAirplaneDTO.getModel())
            .seatCapacity(updateAirplaneDTO.getSeatCapacity())
            .manufactureYear(updateAirplaneDTO.getManufactureYear())
            .build();
        
        return convertToAirplaneResponseDTO(airplaneRepository.save(airplane));
    }

    @Override
    public AirplaneResponseDTO deleteAirplane(String id){
        Airplane airplane = airplaneRepository.findById(id).orElse(null);

        if (airplane == null) {
            return null;
        }

        airplaneRepository.delete(airplane);

        return convertToAirplaneResponseDTO(airplane);
    }

    private AirplaneResponseDTO convertToAirplaneResponseDTO(Airplane airplane) {
        if (airplane == null) {
            return null;
        }

        return AirplaneResponseDTO.builder()
            .id(airplane.getId())
            .airlineId(airplane.getAirline().getId())
            .model(airplane.getModel())
            .seatCapacity(airplane.getSeatCapacity())
            .manufactureYear(airplane.getManufactureYear())
            .createdAt(airplane.getCreatedAt())
            .updatedAt(airplane.getUpdatedAt())
            .build();
    }
}
