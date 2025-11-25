package apap.ti._5.flight_2306165660_be.dto.flight.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class ClassFlightResponseDTO {
    private Integer id;

    private String classType;

    private int seatCapacity;

    private int availableSeats;

    private float price;

    private String message;
}
