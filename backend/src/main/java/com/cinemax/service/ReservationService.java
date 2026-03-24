package com.cinemax.service;

import com.cinemax.model.Reservation;
import com.cinemax.model.Showtime;
import com.cinemax.model.User;
import com.cinemax.repository.ReservationRepository;
import com.cinemax.repository.ShowtimeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final ShowtimeRepository showtimeRepository;

    public ReservationService(ReservationRepository reservationRepository,
                              ShowtimeRepository showtimeRepository) {
        this.reservationRepository = reservationRepository;
        this.showtimeRepository = showtimeRepository;
    }

    @Transactional
    public Reservation book(User user, Long showtimeId, int seats) {
        Showtime showtime = showtimeRepository.findById(showtimeId)
                .orElseThrow(() -> new IllegalArgumentException("Séance introuvable : " + showtimeId));

        if (showtime.getAvailableSeats() < seats) {
            throw new IllegalStateException("Places insuffisantes");
        }

        showtime.setAvailableSeats(showtime.getAvailableSeats() - seats);
        showtimeRepository.save(showtime);

        double total = showtime.getPrice() * seats;
        Reservation res = new Reservation(user, showtime, seats, total, "CONFIRMED");
        return reservationRepository.save(res);
    }

    public Optional<Reservation> findById(Long id) {
        return reservationRepository.findById(id);
    }

    public List<Reservation> findByUserId(Long userId) {
        return reservationRepository.findByUserId(userId);
    }

    @Transactional
    public Reservation cancel(Long reservationId) {
        Reservation res = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new IllegalArgumentException("Réservation introuvable"));
        res.setStatus("CANCELLED");
        Showtime s = res.getShowtime();
        s.setAvailableSeats(s.getAvailableSeats() + res.getNumberOfSeats());
        showtimeRepository.save(s);
        return reservationRepository.save(res);
    }
}
