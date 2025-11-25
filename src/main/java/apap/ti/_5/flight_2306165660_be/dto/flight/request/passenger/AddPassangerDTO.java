package apap.ti._5.flight_2306165660_be.dto.flight.request.passenger;

import java.util.Date;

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
public class AddPassangerDTO {
    @NotBlank(message = "Full name is required")
    private String fullName;

    @NotBlank(message = "Birth date is required")
    private Date birthDate;

    @NotNull(message = "Gender is required")
    private int gender;

    @NotBlank(message = "Passport id is required")
    private String idPassport;
}
