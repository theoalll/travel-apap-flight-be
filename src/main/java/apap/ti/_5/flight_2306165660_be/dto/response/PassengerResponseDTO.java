package apap.ti._5.flight_2306165660_be.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.UUID;

import apap.ti._5.flight_2306165660_be.model.Seat;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class PassengerResponseDTO {
    private UUID id;

    private String bookingId;

    private String fullName;

    private Date birthDate;

    /*
     * 1: male
     * 2: female
     * 3: other
     */
    private int gender;

    private String idPassport;

    private List<Integer> listSeatId;

    private List<String> listSeatCode;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private String message;

}
