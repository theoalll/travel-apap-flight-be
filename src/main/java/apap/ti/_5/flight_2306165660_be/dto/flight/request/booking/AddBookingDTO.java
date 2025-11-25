package apap.ti._5.flight_2306165660_be.dto.flight.request.booking;

import java.util.List;

import apap.ti._5.flight_2306165660_be.dto.flight.helper.PassengerSeatDTO;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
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

    @NotNull(message = "Full name is required")
    private int classFlightId;

    @NotEmpty(message = "Passenger and seat list is required")
    private List<PassengerSeatDTO> passangerSeatList;

    @NotBlank(message = "Email is required")
    private String contactEmail;

    @NotBlank(message = "Phone is required")
    private String contactPhone;

    @NotNull(message = "Passenger count is required")
    private int passengerCount;
}