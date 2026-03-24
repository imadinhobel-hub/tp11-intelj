package com.cinemax.service;

import com.cinemax.model.Movie;
import com.cinemax.repository.MovieRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MovieServiceTest {

    @Mock
    private MovieRepository movieRepository;

    @InjectMocks
    private MovieService movieService;

    private Movie dune;
    private Movie oppenheimer;

    @BeforeEach
    void setUp() {
        dune = new Movie("Dune: Part Two", "Desc", "Villeneuve", 166, "SF", 8.5, "");
        dune.setId(1L);
        oppenheimer = new Movie("Oppenheimer", "Desc", "Nolan", 180, "Biopic", 8.9, "");
        oppenheimer.setId(2L);
    }

    @Test
    void findAll_returnsAllMovies() {
        when(movieRepository.findAll()).thenReturn(List.of(dune, oppenheimer));

        List<Movie> result = movieService.findAll();

        assertThat(result).hasSize(2);
    }

    @Test
    void findById_returnsMovieWhenExists() {
        when(movieRepository.findById(1L)).thenReturn(Optional.of(dune));

        assertThat(movieService.findById(1L)).contains(dune);
    }

    @Test
    void findById_returnsEmptyWhenNotFound() {
        when(movieRepository.findById(99L)).thenReturn(Optional.empty());

        assertThat(movieService.findById(99L)).isEmpty();
    }

    @Test
    void searchByTitle_delegatesToRepository() {
        when(movieRepository.searchByTitle("dune")).thenReturn(List.of(dune));

        assertThat(movieService.searchByTitle("dune")).containsExactly(dune);
    }

    @Test
    void findTopRated_returnsMoviesAboveThreshold() {
        when(movieRepository.findTopRated(8.0)).thenReturn(List.of(oppenheimer, dune));

        List<Movie> result = movieService.findTopRated(8.0);

        assertThat(result).hasSize(2);
        assertThat(result).allMatch(m -> m.getRating() >= 8.0);
    }

    @Test
    void findByGenre_returnsMatchingMovies() {
        when(movieRepository.findByGenre("SF")).thenReturn(List.of(dune));

        assertThat(movieService.findByGenre("SF")).containsExactly(dune);
    }

    @Test
    void save_persistsAndReturnsMovie() {
        when(movieRepository.save(any())).thenReturn(dune);

        Movie result = movieService.save(dune);

        assertThat(result.getId()).isEqualTo(1L);
        verify(movieRepository).save(dune);
    }
}