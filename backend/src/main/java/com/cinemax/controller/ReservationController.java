package com.cinemax.controller;

import com.cinemax.model.Reservation;
import com.cinemax.model.User;
import com.cinemax.service.ReservationService;
import com.cinemax.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    private final ReservationService reservationService;
    private final UserService userService;

    public ReservationController(ReservationService reservationService,
                                  UserService userService) {
        this.reservationService = reservationService;
        this.userService = userService;
    }

    @PostMapping
    public ResponseEntity<?> book(@RequestBody Map<String, Object> body,
                                   Authentication auth) {
        String username = auth.getName();
        User user = userService.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Long showtimeId = Long.valueOf(body.get("showtimeId").toString());
        int seats = Integer.parseInt(body.get("seats").toString());

        try {
            Reservation res = reservationService.book(user, showtimeId, seats);
            return ResponseEntity.ok(Map.of(
                    "id", res.getId(),
                    "status", res.getStatus(),
                    "totalPrice", res.getTotalPrice()
            ));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id, Authentication auth) {
        Optional<Reservation> res = reservationService.findById(id);
        return res.map(ResponseEntity::ok)
                  .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Reservation>> getByUser(@PathVariable Long userId,
                                                        Authentication auth) {
        List<Reservation> reservations = reservationService.findByUserId(userId);
        return ResponseEntity.ok(reservations);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> cancel(@PathVariable Long id, Authentication auth) {
        try {
            Reservation cancelled = reservationService.cancel(id);
            return ResponseEntity.ok(Map.of("status", cancelled.getStatus()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
