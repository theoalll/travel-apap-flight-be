package apap.ti._5.flight_2306165660_be.dto.flight.request.flight;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class AddFlightDTO {
    @NotBlank(message = "Airline id is required")
    private String airlineId;

    @NotBlank(message = "Airplane id is required")
    private String airplaneId;

    @NotBlank(message = "Origin airport code id is required")
    private String originAirportCode;

    @NotBlank(message = "Origin airport Name id is required")
    private String originAirportName;

    @NotBlank(message = "Origin airport Country id is required")
    private String originAirportCountry;

    @NotBlank(message = "Origin airport City id is required")
    private String originAirportCity;

    @NotBlank(message = "Destination airport code id is required")
    private String destinationAirportCode;

    @NotBlank(message = "Destination airport Name id is required")
    private String destinationAirportName;

    @NotBlank(message = "Destination airport City id is required")
    private String destinationAirportCity;

    @NotBlank(message = "Destination airport Country id is required")
    private String destinationAirportCountry;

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

    @NotNull(message = "Flight status is required")
    @Min(value = 1, message = "Flight status must be between 1 and 5")
    @Max(value = 5, message = "Flight status must be between 1 and 5")
    private int status;
}
