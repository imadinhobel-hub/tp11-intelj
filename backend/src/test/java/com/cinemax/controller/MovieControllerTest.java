package com.cinemax.controller;

import com.cinemax.model.Movie;
import com.cinemax.service.MovieService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(MovieController.class)
class MovieControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MovieService movieService;

    private Movie dune;

    @BeforeEach
    void setUp() {
        dune = new Movie("Dune: Part Two", "Description", "Villeneuve", 166, "SF", 8.5, "");
        dune.setId(1L);
    }

    @Test
    void findAll_returnsMovieList() throws Exception {
        when(movieService.findAll()).thenReturn(List.of(dune));

        mockMvc.perform(get("/api/movies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Dune: Part Two"));
    }

    @Test
    void findById_returnsMovieWhenFound() throws Exception {
        when(movieService.findById(1L)).thenReturn(Optional.of(dune));

        mockMvc.perform(get("/api/movies/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Dune: Part Two"))
                .andExpect(jsonPath("$.director").value("Villeneuve"));
    }

    @Test
    void findById_returns404WhenNotFound() throws Exception {
        when(movieService.findById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/movies/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void search_returnsMatchingMovies() throws Exception {
        when(movieService.searchByTitle("dune")).thenReturn(List.of(dune));

        mockMvc.perform(get("/api/movies/search").param("title", "dune"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Dune: Part Two"));
    }

    @Test
    void search_returnsEmptyListWhenNoMatch() throws Exception {
        when(movieService.searchByTitle("unknown")).thenReturn(List.of());

        mockMvc.perform(get("/api/movies/search").param("title", "unknown"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void importFromXml_returns200OnValidXml() throws Exception {
        String xml = "<movie><title>Test</title><description>Desc</description>" +
                     "<director>Dir</director><genre>Action</genre></movie>";
        Movie saved = new Movie("Test", "Desc", "Dir", 120, "Action", 0.0, "");
        saved.setId(5L);
        when(movieService.save(any())).thenReturn(saved);

        mockMvc.perform(post("/api/movies/import")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content(xml))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Test"));
    }
}
