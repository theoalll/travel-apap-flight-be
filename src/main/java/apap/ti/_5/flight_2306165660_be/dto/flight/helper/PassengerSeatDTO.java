package apap.ti._5.flight_2306165660_be.dto.flight.helper;

import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PassengerSeatDTO {
    private UUID passengerId;

    private int seatId;
}
