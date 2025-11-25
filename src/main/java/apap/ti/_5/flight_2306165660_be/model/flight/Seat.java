package apap.ti._5.flight_2306165660_be.model.flight;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.LocalDateTime;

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

    @ToString.Exclude
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_passenger", referencedColumnName = "id")
    private Passenger passenger;

    @Column(name = "seat_code", nullable = false)
    @Pattern(
        regexp = "^[A-Z]{2,3}-[A-Z]{3}-\\d{3}-(EC|BU|FI)\\d{3}$",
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
        this.isDeleted = false;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
