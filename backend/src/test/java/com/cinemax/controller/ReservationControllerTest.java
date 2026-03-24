package com.cinemax.controller;

import com.cinemax.model.*;
import com.cinemax.service.ReservationService;
import com.cinemax.service.UserService;
import com.cinemax.util.JwtUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ReservationController.class)
class ReservationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ReservationService reservationService;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private JwtUtil jwtUtil;

    private User alice;
    private Movie movie;
    private Showtime showtime;
    private Reservation reservation;

    @BeforeEach
    void setUp() {
        alice = new User("alice", "alice@test.com", "hash", "USER");
        alice.setId(1L);

        movie = new Movie("Dune", "Desc", "Villeneuve", 166, "SF", 8.5, "");
        movie.setId(1L);

        showtime = new Showtime(movie, LocalDateTime.now().plusDays(1), "Salle 1", 100, 50, 12.50);
        showtime.setId(1L);

        reservation = new Reservation(alice, showtime, 2, 25.0, "CONFIRMED");
        reservation.setId(1L);
    }

    @Test
    @WithMockUser(username = "alice")
    void book_returns200OnSuccess() throws Exception {
        when(userService.findByUsername("alice")).thenReturn(Optional.of(alice));
        when(reservationService.book(eq(alice), eq(1L), eq(2))).thenReturn(reservation);

        mockMvc.perform(post("/api/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("showtimeId", 1, "seats", 2))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CONFIRMED"))
                .andExpect(jsonPath("$.totalPrice").value(25.0));
    }

    @Test
    @WithMockUser(username = "alice")
    void book_returns409WhenNotEnoughSeats() throws Exception {
        when(userService.findByUsername("alice")).thenReturn(Optional.of(alice));
        when(reservationService.book(any(), any(), anyInt()))
                .thenThrow(new IllegalStateException("Places insuffisantes"));

        mockMvc.perform(post("/api/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("showtimeId", 1, "seats", 99))))
                .andExpect(status().isConflict());
    }

    @Test
    @WithMockUser(username = "alice")
    void getById_returns200WhenFound() throws Exception {
        when(reservationService.findById(1L)).thenReturn(Optional.of(reservation));

        mockMvc.perform(get("/api/reservations/1"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "alice")
    void getById_returns404WhenNotFound() throws Exception {
        when(reservationService.findById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/reservations/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = "alice")
    void getByUser_returnsReservationList() throws Exception {
        when(reservationService.findByUserId(1L)).thenReturn(List.of(reservation));

        mockMvc.perform(get("/api/reservations/user/1"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "alice")
    void cancel_returns200OnSuccess() throws Exception {
        reservation.setStatus("CANCELLED");
        when(reservationService.cancel(1L)).thenReturn(reservation);

        mockMvc.perform(delete("/api/reservations/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));
    }

    @Test
    @WithMockUser(username = "alice")
    void cancel_returns404WhenNotFound() throws Exception {
        when(reservationService.cancel(99L))
                .thenThrow(new IllegalArgumentException("Réservation introuvable"));

        mockMvc.perform(delete("/api/reservations/99"))
                .andExpect(status().isNotFound());
    }
}
