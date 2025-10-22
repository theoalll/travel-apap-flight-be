package apap.ti._5.flight_2306165660_be.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.List;

import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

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
@SQLRestriction("is_deleted = false")
public class Flight {
    @Id
    @Pattern(
        regexp = "^[A-Z]{2,3}-[A-Z]{3}-\\d{3}$",
        message = "ID airplane harus memiliki format 2-3 huruf, tanda '-', 3 huruf, tanda '-', lalu 3 angka (contoh: GA-XYZ-001)"
    )
    private String id;


    @ToString.Exclude
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_airline", referencedColumnName = "id")
    private Airline airline;

    private String airlineId;

    @ToString.Exclude
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_airplane", referencedColumnName = "id")
    private Airplane airplane;

    private String airplaneId;

    @Column(name = "origin_airport_code", nullable = false)
    private String originAirportCode;

    @Column(name = "destination_airport_code", nullable = false)
    private String destinationAirportCode;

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

    @Column(name = "facilities", nullable = false, columnDefinition = "TEXT")
    private String facilities;

    @Column(name = "status", nullable = false)
    @Min(1)
    @Max(5)
    private int status;

    @ToString.Exclude
    @OneToMany(mappedBy = "flight", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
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
        this.isDeleted = false;
        this.airlineId = this.airline.getId();
        this.airplaneId = this.airplane.getId();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
        this.airlineId = this.airline.getId();
        this.airplaneId = this.airplane.getId();
    }
}
