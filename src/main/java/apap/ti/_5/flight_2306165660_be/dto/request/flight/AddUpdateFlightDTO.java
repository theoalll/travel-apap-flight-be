package apap.ti._5.flight_2306165660_be.dto.request.flight;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class AddUpdateFlightDTO {
    @NotBlank(message = "Flight id is required")
    private String id;

    @NotBlank(message = "Airline id is required")
    private String airlineId;

    @NotBlank(message = "Airplane id is required")
    private String airplaneId;

    @NotBlank(message = "Origin airport code id is required")
    private String originAirportCode;

    @NotBlank(message = "Destination airport code id is required")
    private String destinationAirportCode;

    @NotNull(message = "Departure time is required")
    private LocalDateTime departureTime;

    @NotNull(message = "Departure time is required")
    private LocalDateTime arrivalTime;

    @NotBlank(message = "Departure terminal is required")
    private String terminal;

    @NotBlank(message = "Departure gate is required")
    private String gate;

    @NotNull(message = "Baggage allowance is required")
    private int baggageAllowance;

    @NotBlank(message = "Flight facilities is required")
    private String facilities;

    @NotNull(message = "Flight status is required")
    private int status;
}
