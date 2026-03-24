package com.cinemax.controller;

import com.cinemax.model.User;
import com.cinemax.service.UserService;
import com.cinemax.util.JwtUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private JwtUtil jwtUtil;

    @Test
    void login_returns200WithTokenOnValidCredentials() throws Exception {
        User user = new User("alice", "alice@test.com", "hash", "USER");
        user.setId(1L);

        when(userService.authenticate("alice", "password123")).thenReturn(true);
        when(userService.findByUsername("alice")).thenReturn(Optional.of(user));
        when(jwtUtil.generateToken("alice", "USER")).thenReturn("mocked.jwt.token");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                Map.of("username", "alice", "password", "password123"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("mocked.jwt.token"))
                .andExpect(jsonPath("$.username").value("alice"));
    }

    @Test
    void login_returns401OnInvalidCredentials() throws Exception {
        when(userService.authenticate("alice", "wrong")).thenReturn(false);

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                Map.of("username", "alice", "password", "wrong"))))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void register_returns200OnSuccess() throws Exception {
        User user = new User("bob", "bob@test.com", "hash", "USER");
        user.setId(2L);

        when(userService.register("bob", "bob@test.com", "pass123")).thenReturn(user);
        when(jwtUtil.generateToken("bob", "USER")).thenReturn("mocked.jwt.token");

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                Map.of("username", "bob", "email", "bob@test.com", "password", "pass123"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("bob"));
    }

    @Test
    void register_returns409WhenEmailTaken() throws Exception {
        when(userService.register(any(), any(), any()))
                .thenThrow(new IllegalArgumentException("Email déjà utilisé"));

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                Map.of("username", "bob", "email", "taken@test.com", "password", "pass"))))
                .andExpect(status().isConflict());
    }
}
