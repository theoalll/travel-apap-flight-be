package apap.ti._5.flight_2306165660_be.dto.flight.response;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import apap.ti._5.flight_2306165660_be.dto.flight.helper.AirportDTO;
import apap.ti._5.flight_2306165660_be.model.flight.ClassFlight;
import apap.ti._5.flight_2306165660_be.model.flight.Seat;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.AttributeOverrides;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class DetailedFlightResponseDTO {
    private String flightNumber;

    private String airlineId;

    private String airlineName;

    private String airplaneId;

    private String airplaneModel;

    @Embedded
    @AttributeOverrides({
        @AttributeOverride(name = "code", column = @Column(name = "origin_code")),
        @AttributeOverride(name = "name", column = @Column(name = "origin_name")),
        @AttributeOverride(name = "city", column = @Column(name = "origin_city")),
        @AttributeOverride(name = "country", column = @Column(name = "origin_country"))
    })
    private AirportDTO originAirport;

    @Embedded
    @AttributeOverrides({
        @AttributeOverride(name = "code", column = @Column(name = "destination_code")),
        @AttributeOverride(name = "name", column = @Column(name = "destination_name")),
        @AttributeOverride(name = "city", column = @Column(name = "destination_city")),
        @AttributeOverride(name = "country", column = @Column(name = "destination_country"))
    })
    private AirportDTO destinationAirport;

    private LocalDateTime departureTime;

    private LocalDateTime arrivalTime;

    private String terminal;

    private String gate;

    private int baggageAllowance;

    private String facilities;

    private String status;

    private List<ClassesDTO> classes;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private boolean inactive;

    @JsonProperty("duration")
    public String getDuration() {
        if (departureTime == null || arrivalTime == null) return null;
        Duration duration = Duration.between(departureTime, arrivalTime);
        long hours = duration.toHours();
        long minutes = duration.toMinutesPart();

        StringBuilder sb = new StringBuilder();
        if (hours > 0) sb.append(hours).append(" hours");
        if (hours > 0 && minutes > 0) sb.append(" ");
        if (minutes > 0) sb.append(minutes).append(" minutes");

        return sb.toString().isEmpty() ? "0 minutes" : sb.toString();
    }

    public List<Seat> seats;

    public static List<ClassesDTO> convertToClassDTO(List<ClassFlight> classFlights) {
        if (classFlights == null) {
            return null;
        }
        return classFlights.stream()
                .map(ClassesDTO::new)
                .collect(Collectors.toList());
    }
}

@Data
class ClassesDTO {
    private String classType;
    private int seatCapacity;
    private int availableSeat;
    private float price;

    public ClassesDTO(ClassFlight classFlight) {
        this.classType = classFlight.getClassType();
        this.seatCapacity = classFlight.getSeatCapacity();
        this.availableSeat = classFlight.getAvailableSeats();
        this.price = classFlight.getPrice();
    }
}