package apap.ti._5.flight_2306165660_be.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

import jakarta.persistence.*;
import jakarta.validation.constraints.Pattern;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name="class_flight")
public class ClassFlight {
    @Id
    private int id;

    @ToString.Exclude
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_flight", referencedColumnName = "id")
    private Flight flight;

    private String flightId;

    @Column(name = "class_type", nullable = false)
    @Pattern(
        regexp = "^(Economy|Business|First)$",
        message = "Tipe kelas hanya boleh bernilai: Economy, Business, atau First"
    )
    private String classType;

    @Column(name = "seat_capacity", nullable = false)
    private int seatCapacity;

    @ToString.Exclude
    @OneToMany(mappedBy = "classFlight", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Seat> classes;

    @Column(name = "seat_available", nullable = false)
    private int availableSeats;

    @Column(name = "price", nullable = false)
    private float price;

    @PrePersist
    protected void onCreate() {
        this.flightId = this.flight.getId();
    }

    @PreUpdate
    protected void onUpdate() {
        this.flightId = this.flight.getId();
    }
}
