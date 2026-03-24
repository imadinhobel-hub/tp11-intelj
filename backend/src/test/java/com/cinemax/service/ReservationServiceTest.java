package com.cinemax.service;

import com.cinemax.model.*;
import com.cinemax.repository.ReservationRepository;
import com.cinemax.repository.ShowtimeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private ShowtimeRepository showtimeRepository;

    @InjectMocks
    private ReservationService reservationService;

    private User user;
    private Movie movie;
    private Showtime showtime;

    @BeforeEach
    void setUp() {
        user = new User("alice", "alice@test.com", "hash", "USER");
        user.setId(1L);

        movie = new Movie("Dune", "Description", "Villeneuve", 166, "SF", 8.5, "");
        movie.setId(1L);

        showtime = new Showtime(movie, LocalDateTime.now().plusDays(1), "Salle 1", 100, 50, 12.50);
        showtime.setId(1L);
    }

    @Test
    void book_createsReservationAndDecreasesAvailableSeats() {
        when(showtimeRepository.findById(1L)).thenReturn(Optional.of(showtime));
        Reservation saved = new Reservation(user, showtime, 2, 25.0, "CONFIRMED");
        saved.setId(1L);
        when(reservationRepository.save(any())).thenReturn(saved);

        Reservation result = reservationService.book(user, 1L, 2);

        assertThat(result.getStatus()).isEqualTo("CONFIRMED");
        assertThat(showtime.getAvailableSeats()).isEqualTo(48);
        verify(showtimeRepository).save(showtime);
        verify(reservationRepository).save(any(Reservation.class));
    }

    @Test
    void book_throwsWhenShowtimeNotFound() {
        when(showtimeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> reservationService.book(user, 99L, 2))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Séance introuvable");
    }

    @Test
    void book_throwsWhenNotEnoughSeats() {
        showtime.setAvailableSeats(1);
        when(showtimeRepository.findById(1L)).thenReturn(Optional.of(showtime));

        assertThatThrownBy(() -> reservationService.book(user, 1L, 5))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("insuffisantes");
    }

    @Test
    void cancel_setsStatusCancelledAndRestoresSeats() {
        Reservation res = new Reservation(user, showtime, 3, 37.50, "CONFIRMED");
        res.setId(1L);
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(res));
        when(reservationRepository.save(any())).thenReturn(res);

        Reservation result = reservationService.cancel(1L);

        assertThat(result.getStatus()).isEqualTo("CANCELLED");
        assertThat(showtime.getAvailableSeats()).isEqualTo(53);
        verify(showtimeRepository).save(showtime);
    }

    @Test
    void cancel_throwsWhenReservationNotFound() {
        when(reservationRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> reservationService.cancel(99L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("introuvable");
    }

    @Test
    void findByUserId_delegatesToRepository() {
        Reservation res = new Reservation(user, showtime, 1, 12.50, "CONFIRMED");
        when(reservationRepository.findByUserId(1L)).thenReturn(List.of(res));

        List<Reservation> results = reservationService.findByUserId(1L);

        assertThat(results).hasSize(1);
    }

    @Test
    void findById_returnsReservationWhenExists() {
        Reservation res = new Reservation(user, showtime, 2, 25.0, "CONFIRMED");
        res.setId(1L);
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(res));

        assertThat(reservationService.findById(1L)).contains(res);
    }
}
