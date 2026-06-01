package com.example.bakerymanaagmentsystem.repo;

import com.example.bakerymanaagmentsystem.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product ,Long> {
    public Optional<Product> findByName(String name);
}
