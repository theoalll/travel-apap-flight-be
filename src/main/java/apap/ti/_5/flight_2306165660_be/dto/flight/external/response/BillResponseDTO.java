package apap.ti._5.flight_2306165660_be.dto.flight.external.response;

import java.time.LocalDateTime;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class BillResponseDTO {
    private UUID id;

    private UUID customerId;

    private String serviceName;

    private String serviceReferenceId;

    private String description;

    private long amount;

    private int status;

    private LocalDateTime createdDate;

    private LocalDateTime updatedDate;

    private LocalDateTime paymentTimestamp;

    private String message;
}
