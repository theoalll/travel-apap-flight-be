package apap.ti._5.flight_2306165660_be.model.flight;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.hibernate.annotations.SQLDelete;

import apap.ti._5.flight_2306165660_be.dto.flight.helper.AirportDTO;
import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name="flight")
@SQLDelete(sql = "UPDATE flight SET is_deleted = true WHERE id = ?")
public class Flight {
    @Id
    @Pattern(
        regexp = "^[A-Z]{2,3}-[A-Z]{3}-\\d{3}$",
        message = "ID flight harus memiliki format 2-3 huruf, tanda '-', 3 huruf, tanda '-', lalu 3 angka (contoh: GA-XYZ-001)"
    )
    private String id;


    @ToString.Exclude
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_airline", referencedColumnName = "id")
    private Airline airline;

    @ToString.Exclude
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_airplane", referencedColumnName = "id")
    private Airplane airplane;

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

    @Column(name = "departure_time", nullable = false)
    private LocalDateTime departureTime;

    @Column(name = "arrival_time", nullable = false)
    private LocalDateTime arrivalTime;

    @Column(name = "terminal", nullable = false)
    private String terminal;

    @Column(name = "gate", nullable = false)
    private String gate;

    @Column(name = "baggage_allowance", nullable = false)
    private int baggageAllowance;

    @Column(name = "facilitieFlightResponseDTOs", nullable = false, columnDefinition = "TEXT")
    private String facilities;

    @Column(name = "status", nullable = false)
    /**
     * 1: scheduled
     * 2: in flight
     * 3: finished
     * 4: delayed
     * 5: cancelled
     */
    @Min(1)
    @Max(5)
    private int status;

    @ToString.Exclude
    @OneToMany(mappedBy = "flight", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<ClassFlight> classes;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "is_deleted", nullable = false)
    private boolean isDeleted;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.classes = new ArrayList<>();
        this.isDeleted = false;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    @PreRemove
    protected void onDelete() {
        this.status = 5;
    }
}
