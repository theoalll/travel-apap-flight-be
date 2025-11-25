package apap.ti._5.flight_2306165660_be.dto.flight.response;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class AirplaneResponseDTO {
    private String id;

    private String airlineId;

    private String airlineName;

    private String model;

    private Integer seatCapacity;

    private Integer manufactureYear;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private String status;

    private String message;
}
