package com.cinemax.controller;

import com.cinemax.model.Showtime;
import com.cinemax.repository.ShowtimeRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/showtimes")
public class ShowtimeController {

    private final ShowtimeRepository showtimeRepository;

    public ShowtimeController(ShowtimeRepository showtimeRepository) {
        this.showtimeRepository = showtimeRepository;
    }

    @GetMapping
    public ResponseEntity<List<Showtime>> findAll() {
        return ResponseEntity.ok(showtimeRepository.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Showtime> findById(@PathVariable Long id) {
        return showtimeRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/movie/{movieId}")
    public ResponseEntity<List<Showtime>> findByMovie(@PathVariable Long movieId) {
        List<Showtime> showtimes = showtimeRepository
                .findByMovieIdAndStartTimeAfter(movieId, LocalDateTime.now());
        return ResponseEntity.ok(showtimes);
    }
}
