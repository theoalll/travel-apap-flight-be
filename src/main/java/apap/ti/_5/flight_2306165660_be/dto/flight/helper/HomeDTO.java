package apap.ti._5.flight_2306165660_be.dto.flight.helper;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HomeDTO {
    private int activeFlightToday;
    private int bookingMadeToday;
    private int airlineRegistered;
}
