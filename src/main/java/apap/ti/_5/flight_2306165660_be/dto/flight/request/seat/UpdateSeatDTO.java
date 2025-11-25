package apap.ti._5.flight_2306165660_be.dto.flight.request.seat;

import java.util.UUID;

import jakarta.validation.constraints.NotBlank;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class UpdateSeatDTO {
    @NotBlank(message = "Seat ID is required")
    private int id;

    @NotBlank(message = "Class flight ID is required")
    private int classflightId;

    private UUID passengerId;
}
