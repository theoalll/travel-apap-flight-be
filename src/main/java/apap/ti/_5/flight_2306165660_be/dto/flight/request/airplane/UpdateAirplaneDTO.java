package apap.ti._5.flight_2306165660_be.dto.flight.request.airplane;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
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
    @Min(value = 1, message = "Seat capacity must be greater than 0")
    private Integer seatCapacity;

    @NotNull(message = "Airplane manufactured year is required")
    @Min(value = 1900, message = "Manufacture year must be at least 1900")
    @Max(value = 2025, message = "Manufacture year must be smaller than 2025")
    private Integer manufactureYear;
}
