package apap.ti._5.flight_2306165660_be.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

import apap.ti._5.flight_2306165660_be.model.ClassFlight;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class FlightResponseDTO {
    private String id;

    private String airlineId;

    private String airplaneId;

    private String originAirportCode;

    private String destinationAirportCode;

    private LocalDateTime departureTime;

    private LocalDateTime arrivalTime;

    private String terminal;

    private String gate;

    private int baggageAllowance;

    private String facilities;

    private String status;

    private List<ClassFlight> classes;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private boolean isDeleted;
}
