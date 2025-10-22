package apap.ti._5.flight_2306165660_be.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.UUID;

import jakarta.persistence.*;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name="booking_passenger")
public class BookingPassenger {
    @Id
    private UUID id;

    @ToString.Exclude
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_booking", referencedColumnName = "id")
    private Booking booking;

    private String bookingId;

    @ToString.Exclude
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_passenger", referencedColumnName = "id")
    private Passenger passenger;

    private UUID passengerId;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.bookingId = this.booking.getId();
        this.passengerId = this.passenger.getId();
    }

    @PreUpdate
    protected void onUpdate() {
        this.bookingId = this.booking.getId();
        this.passengerId = this.passenger.getId();
    }
}
