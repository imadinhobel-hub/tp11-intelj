package com.cinemax.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "showtimes")
@Data
@NoArgsConstructor
public class Showtime {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "movie_id", nullable = false)
    private Movie movie;

    @Column(nullable = false)
    private LocalDateTime startTime;

    @Column(nullable = false)
    private String room;

    @Column(nullable = false)
    private Integer totalSeats;

    @Column(nullable = false)
    private Integer availableSeats;

    @Column(nullable = false)
    private Double price;

    public Showtime(Movie movie, LocalDateTime startTime, String room,
                    Integer totalSeats, Integer availableSeats, Double price) {
        this.movie = movie;
        this.startTime = startTime;
        this.room = room;
        this.totalSeats = totalSeats;
        this.availableSeats = availableSeats;
        this.price = price;
    }
}
