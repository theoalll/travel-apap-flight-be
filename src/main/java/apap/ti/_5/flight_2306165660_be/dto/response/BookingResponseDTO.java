package apap.ti._5.flight_2306165660_be.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class BookingResponseDTO {
    private String id;

    private String flightId;

    private int classFlightId;

    private String contactEmail;

    private String contactPhone;

    private int passengerCount;

    /*
     * 1: unpaid
     * 2: paid
     * 3: cancelled
     * 4: rescheduled
     */
    private int status;

    private float totalPrice;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private boolean isDeleted;

    private String message;
}