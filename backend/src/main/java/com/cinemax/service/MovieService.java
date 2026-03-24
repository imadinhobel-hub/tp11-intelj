package com.cinemax.service;

import com.cinemax.model.Movie;
import com.cinemax.repository.MovieRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class MovieService {

    private final MovieRepository movieRepository;

    public MovieService(MovieRepository movieRepository) {
        this.movieRepository = movieRepository;
    }

    public List<Movie> findAll() {
        return movieRepository.findAll();
    }

    public Optional<Movie> findById(Long id) {
        return movieRepository.findById(id);
    }


    public List<Movie> searchByTitle(String title) {
        return movieRepository.searchByTitle(title);
    }

    public List<Movie> findTopRated(Double minRating) {
        return movieRepository.findTopRated(minRating);
    }

    public List<Movie> findByGenre(String genre) {
        return movieRepository.findByGenre(genre);
    }

    public Movie save(Movie movie) {
        return movieRepository.save(movie);
    }
}
