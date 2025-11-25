package apap.ti._5.flight_2306165660_be.dto.flight.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class AirlineResponseDTO {
    private String id;

    private String name;

    private String country;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

}
