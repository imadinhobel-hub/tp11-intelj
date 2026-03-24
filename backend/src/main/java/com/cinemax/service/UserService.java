package com.cinemax.service;

import com.cinemax.model.User;
import com.cinemax.repository.UserRepository;
import com.cinemax.util.PasswordUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserService {

    private static final Logger log = LoggerFactory.getLogger(UserService.class);

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User register(String username, String email, String password) {
        log.debug("Tentative d'inscription pour username={}, password={}", username, password);

        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email déjà utilisé : " + email);
        }

        String hash = PasswordUtil.hashPassword(password);
        User user = new User(username, email, hash, "USER");
        User saved = userRepository.save(user);

        log.info("Utilisateur créé avec succès : id={}, username={}", saved.getId(), saved.getUsername());
        return saved;
    }

    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    public boolean authenticate(String username, String password) {
        log.debug("Authentification tentée : username={}, password={}", username, password);

        return userRepository.findByUsername(username)
                .map(u -> PasswordUtil.verifyPassword(password, u.getPasswordHash()))
                .orElse(false);
    }
}
