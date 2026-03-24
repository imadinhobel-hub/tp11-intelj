package com.cinemax.service;

import com.cinemax.model.User;
import com.cinemax.repository.UserRepository;
import com.cinemax.util.PasswordUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    private User alice;

    @BeforeEach
    void setUp() {
        alice = new User("alice", "alice@test.com",
                PasswordUtil.hashPassword("password123"), "USER");
        alice.setId(1L);
    }

    @Test
    void register_savesUserWithHashedPassword() {
        when(userRepository.existsByEmail("alice@test.com")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenReturn(alice);

        User result = userService.register("alice", "alice@test.com", "password123");

        assertThat(result.getUsername()).isEqualTo("alice");
        verify(userRepository).save(argThat(u ->
                !u.getPasswordHash().equals("password123")
        ));
    }

    @Test
    void register_throwsWhenEmailAlreadyExists() {
        when(userRepository.existsByEmail("alice@test.com")).thenReturn(true);

        assertThatThrownBy(() -> userService.register("alice", "alice@test.com", "pass"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("déjà utilisé");
    }

    @Test
    void authenticate_returnsTrueForValidCredentials() {
        when(userRepository.findByUsername("alice")).thenReturn(Optional.of(alice));

        assertThat(userService.authenticate("alice", "password123")).isTrue();
    }

    @Test
    void authenticate_returnsFalseForWrongPassword() {
        when(userRepository.findByUsername("alice")).thenReturn(Optional.of(alice));

        assertThat(userService.authenticate("alice", "wrong")).isFalse();
    }

    @Test
    void authenticate_returnsFalseForUnknownUser() {
        when(userRepository.findByUsername("unknown")).thenReturn(Optional.empty());

        assertThat(userService.authenticate("unknown", "pass")).isFalse();
    }

    @Test
    void findByUsername_delegatesToRepository() {
        when(userRepository.findByUsername("alice")).thenReturn(Optional.of(alice));

        assertThat(userService.findByUsername("alice")).contains(alice);
    }
}
