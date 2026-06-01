package com.example.bakerymanaagmentsystem.repo;

import com.example.bakerymanaagmentsystem.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category,Long> {
}
