package apap.ti._5.flight_2306165660_be.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import apap.ti._5.flight_2306165660_be.dto.helper.AirportDTO;
import apap.ti._5.flight_2306165660_be.model.ClassFlight;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.AttributeOverrides;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class FlightResponseDTO {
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

    private boolean isDeleted;

    public static List<ClassesDTO> convertToClassDTO(List<ClassFlight> classFlights) {
        if (classFlights == null) {
            return null;
        }
        return classFlights.stream()
                .map(classFlight -> new ClassesDTO(classFlight))
                .collect(Collectors.toList());
    }
}

@Data
class ClassesDTO {
    private String classType;
    private int seatCapacity;
    private int availableSeat;
    private float price;

    public ClassesDTO (ClassFlight classFlight) {
        this.classType = classFlight.getClassType();
        this.seatCapacity = classFlight.getSeatCapacity();
        this.availableSeat = classFlight.getAvailableSeats();
        this.price = classFlight.getPrice();
    }
}