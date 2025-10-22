package apap.ti._5.flight_2306165660_be.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.UUID;

import jakarta.persistence.*;
import jakarta.validation.constraints.Pattern;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name="seat")
public class Seat {
    @Id
    private int id;

    @ToString.Exclude
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_class_flight", referencedColumnName = "id")
    private ClassFlight classFlight;

    private int classFlightId;

    @ToString.Exclude
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_passenger", referencedColumnName = "id")
    private Passenger passenger;

    private UUID passengerId;

    @Column(name = "seat_code", nullable = false)
    @Pattern(
        regexp = "^[A-Z]{2,3}-[A-Z]{3}-\\d{3}-(Economy|Business|First)$",
        message = "Kode kursi tidak sesuai pola"
    )
    private String seatCode;

    @Column(name = "is_booked", nullable = false)
    private boolean isBooked;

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
        this.classFlightId = this.classFlight.getId();
        this.passengerId = this.passenger.getId();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
