package com.cinemax.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "movies")
@Data
@NoArgsConstructor
public class Movie {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(length = 2000)
    private String description;

    private String director;

    private Integer durationMinutes;

    private String genre;

    private Double rating;

    private String imageUrl;

    public Movie(String title, String description, String director,
                 Integer durationMinutes, String genre, Double rating, String imageUrl) {
        this.title = title;
        this.description = description;
        this.director = director;
        this.durationMinutes = durationMinutes;
        this.genre = genre;
        this.rating = rating;
        this.imageUrl = imageUrl;
    }
}
