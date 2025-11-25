package apap.ti._5.flight_2306165660_be.dto.bill.external.response;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class CustomerCouponDTO {
    private String id;
    private String customerId;
    private CouponDTO coupon;
    private String uniqueCode;
    private LocalDateTime usedAt;
    private LocalDateTime createdAt;
}
