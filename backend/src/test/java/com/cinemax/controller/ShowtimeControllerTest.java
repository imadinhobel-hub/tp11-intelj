package com.cinemax.controller;

import com.cinemax.model.Movie;
import com.cinemax.model.Showtime;
import com.cinemax.repository.ShowtimeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ShowtimeController.class)
class ShowtimeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ShowtimeRepository showtimeRepository;

    private Showtime showtime;

    @BeforeEach
    void setUp() {
        Movie movie = new Movie("Dune", "Desc", "Villeneuve", 166, "SF", 8.5, "");
        movie.setId(1L);
        showtime = new Showtime(movie, LocalDateTime.now().plusDays(1), "Salle 1", 100, 80, 12.50);
        showtime.setId(1L);
    }

    @Test
    void findAll_returnsShowtimeList() throws Exception {
        when(showtimeRepository.findAll()).thenReturn(List.of(showtime));

        mockMvc.perform(get("/api/showtimes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].room").value("Salle 1"));
    }

    @Test
    void findById_returnsShowtimeWhenFound() throws Exception {
        when(showtimeRepository.findById(1L)).thenReturn(Optional.of(showtime));

        mockMvc.perform(get("/api/showtimes/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.price").value(12.50));
    }

    @Test
    void findById_returns404WhenNotFound() throws Exception {
        when(showtimeRepository.findById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/showtimes/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void findByMovie_returnsUpcomingShowtimes() throws Exception {
        when(showtimeRepository.findByMovieIdAndStartTimeAfter(eq(1L), any()))
                .thenReturn(List.of(showtime));

        mockMvc.perform(get("/api/showtimes/movie/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].availableSeats").value(80));
    }

    @Test
    void findByMovie_returnsEmptyListWhenNoShowtimes() throws Exception {
        when(showtimeRepository.findByMovieIdAndStartTimeAfter(eq(99L), any()))
                .thenReturn(List.of());

        mockMvc.perform(get("/api/showtimes/movie/99"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }
}