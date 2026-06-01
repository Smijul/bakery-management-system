package com.example.bakerymanaagmentsystem.service;

import com.example.bakerymanaagmentsystem.dto.UserRequest;
import com.example.bakerymanaagmentsystem.dto.UserResponse;
import com.example.bakerymanaagmentsystem.enums.Role;
import com.example.bakerymanaagmentsystem.model.User;
import com.example.bakerymanaagmentsystem.repo.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    private final UserRepository repository;

    @Autowired
    private PasswordEncoder passwordEncoder;


    public UserService(UserRepository repository) {
        this.repository = repository;
    }

    // ➕ CREATE
    public UserResponse create(UserRequest request) {


        repository.findByUsername(request.username())
                .ifPresent(u -> {
                    throw new RuntimeException("Username already exists");
                });


        User user = new User();
        user.setRole(Role.valueOf(request.role().toUpperCase()));
        user.setUsername(request.username());
        user.setEmail(request.email());

        user.setPassword(passwordEncoder.encode(request.password()));

        return mapToResponse(repository.save(user));
    }

    // 📄 GET ALL
    public List<UserResponse> getAll() {
        return repository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // 🔍 GET BY ID
    public UserResponse getById(Long id) {
        User user = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return mapToResponse(user);
    }

    // ✏ UPDATE
    public UserResponse update(Long id, UserRequest request) {

        User user = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setUsername(request.username());
        user.setRole(Role.valueOf(request.role().toUpperCase()));
        user.setEmail(request.email());
        user.setPassword(request.password());

        return mapToResponse(repository.save(user));
    }

    // ❌ DELETE
    public void delete(Long id) {
        repository.deleteById(id);
    }

    // 🔁 MAPPER
    private UserResponse mapToResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getRole().name(),
                user.getEmail()
        );
    }
}