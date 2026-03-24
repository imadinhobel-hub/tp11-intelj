package com.cinemax.config;

import com.cinemax.model.Movie;
import com.cinemax.model.Showtime;
import com.cinemax.model.User;
import com.cinemax.repository.MovieRepository;
import com.cinemax.repository.ShowtimeRepository;
import com.cinemax.repository.UserRepository;
import com.cinemax.util.PasswordUtil;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDateTime;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner seedDatabase(UserRepository userRepo,
                                          MovieRepository movieRepo,
                                          ShowtimeRepository showtimeRepo) {
        return args -> {
            // Users
            User alice = userRepo.save(new User("alice", "alice@cinemax.fr",
                    PasswordUtil.hashPassword("password123"), "USER"));
            User bob = userRepo.save(new User("bob", "bob@cinemax.fr",
                    PasswordUtil.hashPassword("hunter2"), "USER"));
            userRepo.save(new User("admin", "admin@cinemax.fr",
                    PasswordUtil.hashPassword("admin2024!"), "ADMIN"));

            // Movies
            Movie dune = movieRepo.save(new Movie(
                    "Dune: Part Two",
                    "Paul Atreides s'allie aux Fremen pour mener la guerre sainte contre les oppresseurs de sa famille.",
                    "Denis Villeneuve", 166, "Science-Fiction", 8.5,
                    "https://image.tmdb.org/t/p/w500/1pdfLvkbY9ohJlCjQH2CZjjYVvJ.jpg"));

            Movie oppenheimer = movieRepo.save(new Movie(
                    "Oppenheimer",
                    "L'histoire du physicien J. Robert Oppenheimer et du développement de la bombe atomique.",
                    "Christopher Nolan", 180, "Biopic", 8.9,
                    "https://image.tmdb.org/t/p/w500/8Gxv8gSFCU0XGDykEGv7zR1n2ua.jpg"));

            Movie poorThings = movieRepo.save(new Movie(
                    "Pauvres Créatures",
                    "La fantastique évolution d'une jeune femme ramenée à la vie par un brillant et peu orthodoxe scientifique.",
                    "Yorgos Lanthimos", 141, "Fantastique", 8.0,
                    "https://image.tmdb.org/t/p/w500/kCGlIMHnOm8JPXSmZ2rlqtB1qAA.jpg"));

            // Showtimes
            LocalDateTime now = LocalDateTime.now();
            showtimeRepo.save(new Showtime(dune, now.plusDays(1).withHour(14).withMinute(0), "Salle 1", 120, 120, 12.50));
            showtimeRepo.save(new Showtime(dune, now.plusDays(1).withHour(20).withMinute(30), "Salle 1", 120, 87, 12.50));
            showtimeRepo.save(new Showtime(oppenheimer, now.plusDays(1).withHour(17).withMinute(0), "Salle 2", 80, 45, 13.00));
            showtimeRepo.save(new Showtime(oppenheimer, now.plusDays(2).withHour(19).withMinute(30), "Salle 2", 80, 80, 13.00));
            showtimeRepo.save(new Showtime(poorThings, now.plusDays(1).withHour(21).withMinute(0), "Salle 3", 60, 60, 11.50));
        };
    }
}
