package apap.ti._5.flight_2306165660_be.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.LocalDateTime;

import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import jakarta.persistence.*;
import jakarta.validation.constraints.Pattern;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name="airplane")
@SQLDelete(sql = "UPDATE airplane SET is_deleted = true WHERE id = ?")
@SQLRestriction("is_deleted = false")
public class Airplane {
    @Id
    @Pattern(
        regexp = "^[A-Z]{2,3}-[A-Z]{3}$",
        message = "ID airplane harus memiliki format 2-3 huruf, tanda '-', lalu 3 huruf (contoh: GA-XYZ)"
    )
    private String id;

    @ToString.Exclude
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_airline", referencedColumnName = "id")
    private Airline airline;

    private String airlineId;

    @Column(name = "model", nullable = false)
    private String model;

    @Column(name = "seat_capacity", nullable = false)
    private Integer seatCapacity;

    @Column(name = "manufacture_year", nullable = false)
    private Integer manufactureYear;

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
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
        this.airlineId = this.airline.getId();
    }
}
