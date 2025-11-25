package apap.ti._5.flight_2306165660_be.dto.flight.request.airplane;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class UpdateAirplaneDTO {
    @NotBlank(message = "Airplane id is required")
    private String id;

    @NotBlank(message = "Airline id is required")
    private String airlineId;

    @NotBlank(message = "Airplane model is required")
    private String model;

    @NotNull(message = "Airplane seat capacity is required")
    private Integer seatCapacity;

    @NotNull(message = "Airplane manufactured year is required")
    private Integer manufactureYear;
}
