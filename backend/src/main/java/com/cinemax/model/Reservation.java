package com.cinemax.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "reservations")
@Data
@NoArgsConstructor
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "showtime_id", nullable = false)
    private Showtime showtime;

    @Column(nullable = false)
    private Integer numberOfSeats;

    @Column(nullable = false)
    private Double totalPrice;

    @Column(nullable = false)
    private LocalDateTime bookedAt;

    @Column(nullable = false)
    private String status;

    public Reservation(User user, Showtime showtime, Integer numberOfSeats,
                       Double totalPrice, String status) {
        this.user = user;
        this.showtime = showtime;
        this.numberOfSeats = numberOfSeats;
        this.totalPrice = totalPrice;
        this.bookedAt = LocalDateTime.now();
        this.status = status;
    }
}
