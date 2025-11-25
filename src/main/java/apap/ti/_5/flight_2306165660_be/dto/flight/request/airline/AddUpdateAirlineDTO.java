package apap.ti._5.flight_2306165660_be.dto.flight.request.airline;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class AddUpdateAirlineDTO {
    @Size(min = 2, max = 3, message = "ID airline harus terdiri dari 2 hingga 3 karakter")
    @NotBlank(message = "Airline id is required")
    private String id;

    @NotBlank(message = "Airline name is required")
    private String name;

    @NotBlank(message = "Airline origin country is required")
    private String country;
}
