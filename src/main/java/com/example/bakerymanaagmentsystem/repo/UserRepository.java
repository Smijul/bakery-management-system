package com.example.bakerymanaagmentsystem.repo;

import com.example.bakerymanaagmentsystem.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository   <User, Long> {

        Optional<User> findByUsername(String username);
}
