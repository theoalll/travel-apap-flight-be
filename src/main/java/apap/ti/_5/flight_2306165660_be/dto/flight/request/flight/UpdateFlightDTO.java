package apap.ti._5.flight_2306165660_be.dto.flight.request.flight;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@AllArgsConstructor
@NoArgsConstructor
@Builder(toBuilder = true)
@Data
public class UpdateFlightDTO {
    @NotBlank(message = "Flight id is required")
    private String id;

    @NotNull(message = "Departure time is required")
    private LocalDateTime departureTime;

    @NotNull(message = "Departure time is required")
    private LocalDateTime arrivalTime;

    @NotBlank(message = "Departure terminal is required")
    private String terminal;

    @NotBlank(message = "Departure gate is required")
    private String gate;

    @NotNull(message = "Baggage allowance is required")
    @Min(value = 0, message = "Baggage allowance must be positive")
    private int baggageAllowance;

    @NotBlank(message = "Flight facilities is required")
    private String facilities;
}
