package apap.ti._5.flight_2306165660_be.dto.flight.external.response;

import java.time.LocalDateTime;
import java.util.UUID;

import lombok.Data;

@Data
public class CustomerResponseDTO {
    private UUID id;
    private String username;
    private String name;
    private String email;
    private String gender;
    private Long balance;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String role;
}
