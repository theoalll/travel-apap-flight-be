package apap.ti._5.flight_2306165660_be.dto.flight.request.passenger;

import java.util.Date;
import java.util.UUID;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class UpdatePassengerDTO {
    @NotBlank
    private UUID id;
    
    @NotBlank(message = "Full name is required")
    private String fullName;

    @NotBlank(message = "Birth date is required")
    private Date birthDate;

    @NotNull(message = "Gender is required")
    @Min(value = 1, message = "Gender must be 1, 2, or 3")
    @Max(value = 3, message = "Gender must be 1, 2, or 3")
    private int gender;

    @NotBlank(message = "Passport id is required")
    private String idPassport;
}
