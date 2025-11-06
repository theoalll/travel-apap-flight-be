package apap.ti._5.flight_2306165660_be.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

import apap.ti._5.flight_2306165660_be.model.Passenger;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class BookingResponseDTO {
    private String id;

    private String flightId;

    private String originAirportCode;

    private String destinationAirportCode;

    private LocalDateTime departureTime;

    private LocalDateTime arrivalTime;

    private String terminal;

    private String gate;

    private String classFlight;

    private String contactEmail;

    private String contactPhone;

    private int passengerCount;

    /*
     * 1: unpaid
     * 2: paid
     * 3: cancelled
     * 4: rescheduled
     */
    private int status;

    private float totalPrice;

    private List<PassengerResponseDTO> passengerList;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private boolean isDeleted;

    private String message;
}