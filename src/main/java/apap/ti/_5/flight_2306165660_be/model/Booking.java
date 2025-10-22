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
import jakarta.validation.constraints.*;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name="booking")
@SQLDelete(sql = "UPDATE booking SET is_deleted = true WHERE id = ?")
@SQLRestriction("is_deleted = false")
public class Booking {
    @Id
    @Pattern(
        regexp = "^[A-Z]{2,3}-[A-Z]{3}-\\d{3}-[A-Z]{3}-[A-Z]{3}-\\d{3}$",
        message = "ID booking harus memiliki format FlightId-OriginAirportCode-DestinationAirportCode-Urutan (contoh: GA-XYZ-001-CGK-DPS-001)"
    )
    private String id;

    @ToString.Exclude
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_flight", referencedColumnName = "id")
    private Flight flight;

    private String flightId;

    @ToString.Exclude
    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_class_flight", referencedColumnName = "id")
    private ClassFlight classFlight;

    private int classFlightId;

    @Column(name = "contact_email", nullable = false)
    @Pattern(
        regexp = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$",
        message = "Format email tidak valid"
    )
    private String email;

    @Column(name = "contact_phone", nullable = false)
    @Pattern(
        regexp = "^[0-9]$",
        message = "Nomor telepon tidak valid"
    )
    private String phone;

    @Column(name = "passenger_count", nullable = false)
    private String passengerCount;

    @Column(name = "status", nullable = false)
    @Min(1)
    @Max(4)
    private int status;

    @Column(name = "total_price", nullable = false)
    private float totalPrice;

    @ToString.Exclude
    @OneToMany(mappedBy = "booking", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Passenger> passengers;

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
        this.flightId = this.flight.getId();
        this.classFlightId = this.classFlight.getId();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
        this.flightId = this.flight.getId();
        this.classFlightId = this.classFlight.getId();
    }
}
