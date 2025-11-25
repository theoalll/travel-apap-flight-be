package apap.ti._5.flight_2306165660_be.dto.flight.helper;

import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Embeddable
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AirportDTO {
    private String code;

    private String name;

    private String city;

    private String country;
}
