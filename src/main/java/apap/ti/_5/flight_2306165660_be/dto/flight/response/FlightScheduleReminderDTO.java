package apap.ti._5.flight_2306165660_be.dto.flight.response;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class FlightScheduleReminderDTO {
    private String flightNumber;
    private String airlineName;
    private String origin;
    private String destination;
    private LocalDateTime departureTime;
    private LocalDateTime remainingTime;
    private int status;
    private int totalPaidBookings;
    private int totalUnpaidBookings;
}
