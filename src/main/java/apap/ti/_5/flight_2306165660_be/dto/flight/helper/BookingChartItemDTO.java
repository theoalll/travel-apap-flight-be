package apap.ti._5.flight_2306165660_be.dto.flight.helper;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BookingChartItemDTO {
    private String flightId;
    private String airlineName;
    private String origin;
    private String destination;
    private Long totalBookings;
    private Double totalRevenue;
}