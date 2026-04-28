package com.restaurant.service;

import com.restaurant.entity.User;
import com.restaurant.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Optional;
import java.util.List;

@Service
public class UserService {

    private final UserRepository repo;

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(); // ✅ FIXED LOCATION

    public UserService(UserRepository repo) {
        this.repo = repo;
    }

    public User register(User user) {
        user.setPassword(encoder.encode(user.getPassword()));
        return repo.save(user);
    }

    public Optional<User> login(String username, String password) {

        Optional<User> user = repo.findByUsername(username);

        if (user.isPresent() && encoder.matches(password, user.get().getPassword())) {
            return user;
        }

        return Optional.empty();
    }

    public List<User> getAllUsers() {
        return repo.findAll();
    }
    public List<User> search(String text) {
        return repo.findByUsernameContainingIgnoreCaseOrFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCaseOrEmailContainingIgnoreCase(
                text, text, text, text
        );
    }
    public void delete(Long id) {
        repo.deleteById(id);
    }
    public void makeAdmin(Long id) {
        System.out.println("SERVICE CALLED");

        User user = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        System.out.println("Before: " + user.getRole());

        user.setRole("ADMIN");

        repo.save(user);

        System.out.println("After: " + user.getRole());
    }
    public void updateRole(Long id, String role) {

        String newRole = role.toUpperCase();

        // ✅ Validate FIRST
        if (!List.of("ADMIN", "CUSTOMER", "RESTAURANT").contains(newRole)) {
            throw new RuntimeException("Invalid role");
        }

        // ✅ Then fetch user
        User user = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // ✅ Update role
        user.setRole(newRole);

        // ✅ Save
        repo.save(user);
    }

}