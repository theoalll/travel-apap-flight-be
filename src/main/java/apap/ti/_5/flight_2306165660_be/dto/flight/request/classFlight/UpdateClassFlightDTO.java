package apap.ti._5.flight_2306165660_be.dto.flight.request.classFlight;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class UpdateClassFlightDTO {
    @Min(1)
    @NotNull(message = "ID is required")
    private int id;

    @NotBlank(message = "Flight id is required")
    private String flightId;

    @NotBlank(message = "Class type is required")
    private String classType;

    @Min(value = 1, message = "Seat capacity must be greater than 0")
    @NotNull(message = "Seat Capacity is required")
    private int seatCapacity;

    @Min(value = 1, message = "Price must be greater than 0")
    @NotNull(message = "Price is required")
    private float price;
}
