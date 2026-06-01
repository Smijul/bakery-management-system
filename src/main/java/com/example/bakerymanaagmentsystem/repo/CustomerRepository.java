package com.example.bakerymanaagmentsystem.repo;

import com.example.bakerymanaagmentsystem.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer,Long> {

    Optional<Customer> findByPhone(String phone);

    @Query("SELECT COUNT(c) FROM Customer c WHERE c.createdAt >= :startOfDay")
    long countNewCustomersToday(@Param("startOfDay") LocalDateTime startOfDay);
}
