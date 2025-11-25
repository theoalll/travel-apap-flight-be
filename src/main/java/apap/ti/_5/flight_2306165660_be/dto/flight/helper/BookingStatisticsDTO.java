package apap.ti._5.flight_2306165660_be.dto.flight.helper;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookingStatisticsDTO {
    private int totalBooking;
    private int totalRevenue;
    private String topPerformanceFlight;
    private int topPerformanceFlightBookings;
    private String month;
}