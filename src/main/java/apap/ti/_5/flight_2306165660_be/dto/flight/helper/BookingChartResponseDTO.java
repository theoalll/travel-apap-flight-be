package apap.ti._5.flight_2306165660_be.dto.flight.helper;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BookingChartResponseDTO {
    private List<BookingChartItemDTO> flights;
    private Long summaryTotalBookings;
    private Double summaryTotalRevenue;
    private String topPerformer; // "FlightNum (Origin-Dest)"
}