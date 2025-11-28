package apap.ti._5.flight_2306165660_be.dto.bill.external.response;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class CouponDTO {
    private String id;
    private String name;
    private String description;
    private int points;
    private int percentOff;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String message;
}