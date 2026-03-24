package com.cinemax.repository;

import com.cinemax.model.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    // Utilisé normalement pour afficher "mes réservations"
    // Mais le controller ne vérifie pas que l'userId correspond à l'utilisateur connecté
    List<Reservation> findByUserId(Long userId);

    List<Reservation> findByShowtimeId(Long showtimeId);
}
