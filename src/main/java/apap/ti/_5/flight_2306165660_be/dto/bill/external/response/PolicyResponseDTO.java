package apap.ti._5.flight_2306165660_be.dto.bill.external.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PolicyResponseDTO {
    private String id;
    private String bookingId;
    private String userId;
    private LocalDate startDate;
    private String status;
    private ServiceEnum service;
    private Integer totalCoverage;
    private Integer totalPrice;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String message;

    // Ordered Plans summary
    private List<OrderedPlanSummaryDTO> orderedPlans;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OrderedPlanSummaryDTO {
        private String id;
        private String status;
        private LocalDate expiredDate;
        private String insurancePlanId;
        private String insurancePlanName;
        private String providerId;
        private Integer expiredByDays;
        private Integer claimsCount;
    }

    enum ServiceEnum {
    ACCOMMODATION,
    FLIGHT,
    TOUR_PACKAGE,
    RENTALS
    }
}