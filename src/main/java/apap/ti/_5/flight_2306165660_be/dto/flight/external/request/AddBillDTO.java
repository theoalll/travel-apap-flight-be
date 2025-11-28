package apap.ti._5.flight_2306165660_be.dto.flight.external.request;

import java.util.UUID;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class AddBillDTO {
    @NotNull(message = "Customer id is required")
    private UUID customerId;

    @NotBlank(message = "Service name is required")
    private String serviceName; // "Flight", "Accommodation", "Insurance", "VehicleRental", "TourPackage"

    @NotBlank(message = "Service reference id is required")
    private String serviceReferenceId;

    @NotBlank(message = "Description is required")
    private String description;

    @NotNull(message = "Amount is required")
    @Min(1)
    private Long amount;
}
