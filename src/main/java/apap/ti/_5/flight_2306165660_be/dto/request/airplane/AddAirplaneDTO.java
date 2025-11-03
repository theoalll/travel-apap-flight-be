package apap.ti._5.flight_2306165660_be.dto.request.airplane;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Year;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class AddAirplaneDTO {
    @NotBlank(message = "Airline id is required")
    private String airlineId;

    @NotBlank(message = "Airplane model is required")
    private String model;

    @NotNull(message = "Airplane seat capacity is required")
    @Min(value = 1, message = "Seat capacity must be greater than 0")
    private Integer seatCapacity;

    @NotNull(message = "Airplane manufacture year is required")
    @Min(value = 1900, message = "Manufacture year must be at least 1900")
    @Max(value = 2025, message = "Manufacture year must be smaller than 2025")
    private Integer manufactureYear;
}
