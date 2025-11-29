package apap.ti._5.flight_2306165660_be.dto.flight.request.booking;

import java.util.List;

import apap.ti._5.flight_2306165660_be.dto.flight.helper.PassengerSeatDTO;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class AddBookingDTO {
    @NotBlank(message = "Flight id is required")
    private String flightId;

    @NotNull(message = "Class flight id is required")
    @Min(value = 1, message = "Class flight id must be greater than 0")
    private int classFlightId;

    @NotEmpty(message = "Passenger and seat list is required")
    private List<PassengerSeatDTO> passangerSeatList;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String contactEmail;

    @NotBlank(message = "Phone is required")
    @Pattern(regexp = "^[0-9]{10,15}$", message = "Phone must be numeric and 10-15 digits")
    private String contactPhone;

    @NotNull(message = "Passenger count is required")
    @Min(value = 1, message = "Passenger count must be greater than 0")
    @Max(value = 10, message = "Passenger count must be smaller than 10")
    private int passengerCount;
}