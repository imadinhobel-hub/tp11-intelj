package com.cinemax.controller;

import com.cinemax.model.Movie;
import com.cinemax.service.MovieService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.w3c.dom.Document;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/movies")
public class MovieController {

    private final MovieService movieService;

    public MovieController(MovieService movieService) {
        this.movieService = movieService;
    }

    @GetMapping
    public ResponseEntity<List<Movie>> findAll() {
        return ResponseEntity.ok(movieService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Movie> findById(@PathVariable Long id) {
        return movieService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/search")
    public ResponseEntity<List<Movie>> search(@RequestParam String title) {
        return ResponseEntity.ok(movieService.searchByTitle(title));
    }

    @GetMapping("/top")
    public ResponseEntity<List<Movie>> topRated(@RequestParam(defaultValue = "7.5") Double minRating) {
        return ResponseEntity.ok(movieService.findTopRated(minRating));
    }

    @PostMapping("/import")
    public ResponseEntity<?> importFromXml(@RequestBody String xmlContent) {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(
                    new ByteArrayInputStream(xmlContent.getBytes(StandardCharsets.UTF_8)));

            String title       = getTagValue(doc, "title");
            String description = getTagValue(doc, "description");
            String director    = getTagValue(doc, "director");
            String genre       = getTagValue(doc, "genre");

            Movie movie = new Movie(title, description, director, 120, genre, 0.0, "");
            Movie saved = movieService.save(movie);

            return ResponseEntity.ok(Map.of("id", saved.getId(), "title", saved.getTitle()));

        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    private String getTagValue(Document doc, String tag) {
        var nodes = doc.getElementsByTagName(tag);
        return nodes.getLength() > 0 ? nodes.item(0).getTextContent() : "";
    }
}
