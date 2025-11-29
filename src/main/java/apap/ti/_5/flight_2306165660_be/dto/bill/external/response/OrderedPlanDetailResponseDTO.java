package apap.ti._5.flight_2306165660_be.dto.bill.external.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderedPlanDetailResponseDTO {
    private String id;
    private String customerName;
    private String insurancePlanId;
    private String insurancePlanName;
    private Integer premium;
    private Integer sumInsured;
    private String status;
    private LocalDate startDate;
    private LocalDate endDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String message;
    
    // Claims list
    private List<ClaimSummaryDTO> claims;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ClaimSummaryDTO {
        private String claimId;
        private String proof;
        private String status;
        private String submissionDate;
        private String acceptanceDate;
        private String acceptedNote;
        private String rejectionDate;
        private String rejectionReason;
        private String rejectionDescription;
    }
}