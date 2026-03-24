package com.cinemax.repository;

import com.cinemax.model.Movie;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MovieRepository extends JpaRepository<Movie, Long> {

    List<Movie> findByGenre(String genre);

    @Query(value = "SELECT * FROM movies WHERE LOWER(title) LIKE LOWER('%" + "#{#title}" + "%')",
            nativeQuery = true)
    List<Movie> searchByTitle(String title);

    @Query("SELECT m FROM Movie m WHERE m.rating >= :minRating ORDER BY m.rating DESC")
    List<Movie> findTopRated(@Param("minRating") Double minRating);
}
