package com.restaurant.controller;
import org.springframework.http.ResponseEntity;
import com.restaurant.entity.User;
import com.restaurant.service.UserService;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

@CrossOrigin
@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private UserService service;

    // REGISTER
    @PostMapping("/register")
    public User register(@RequestBody User user) {
        return service.register(user);
    }

    // LOGIN
    @PostMapping("/login")
    public User login(@RequestBody User user) {
        return service.login(user.getUsername(), user.getPassword())
                .orElseThrow(() -> new RuntimeException("Invalid credentials"));
    }

    @GetMapping("/users")
    public List<User> getAllUsers() {
        return service.getAllUsers();
    }
    // GET ALL USERS
    @GetMapping("/search")
    public List<User> search(@RequestParam String q) {
        return service.search(q);
    }
// delete
    @DeleteMapping("/{id}")
    public void deleteUser(@PathVariable Long id) {
        service.delete(id);
    }
    @PutMapping("/{id}")
    public User updateUser(@PathVariable Long id, @RequestBody User user) {
        user.setId(id);
        return service.register(user);
    }
    @PutMapping("/make-admin/{id}")
    public ResponseEntity<?> makeAdmin(@PathVariable Long id) {
        System.out.println("MAKE ADMIN HIT: " + id); // 👈 ADD THIS
        service.makeAdmin(id);
        return ResponseEntity.ok("User updated");
    }
    @PutMapping("/update-role/{id}")
    public ResponseEntity<?> updateRole(
            @PathVariable Long id,
            @RequestParam String role
    ) {
        System.out.println("UPDATE ROLE HIT: " + id + " -> " + role);
        service.updateRole(id, role);
        return ResponseEntity.ok("Role updated");
    }
}