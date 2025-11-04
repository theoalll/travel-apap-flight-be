package apap.ti._5.flight_2306165660_be.dto.request.passenger;

import java.util.Date;
import java.util.List;
import java.util.UUID;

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
    
    @NotBlank(message = "Booking id is required")
    private String bookingId;

    @NotBlank(message = "Full name is required")
    private String fullName;

    @NotBlank(message = "Birth date is required")
    private Date birthDate;

    @NotNull(message = "Gender is required")
    private int gender;

    @NotBlank(message = "Passport id is required")
    private String idPassport;

    @NotBlank(message = "List seat is required")
    private List<Integer> seatListId;
}
