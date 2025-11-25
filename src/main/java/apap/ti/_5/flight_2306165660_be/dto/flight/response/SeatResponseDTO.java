package apap.ti._5.flight_2306165660_be.dto.flight.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class SeatResponseDTO {
    private Integer id;

    private int classFlightId;

    private UUID passengerId;

    private String seatCode;

    private boolean isBooked;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private String message;
}
