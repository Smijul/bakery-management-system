package com.example.bakerymanaagmentsystem.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String paymentMethod; // CASH, UPI, CARD
    private BigDecimal amount;

    private String status; // PAID, PENDING, FAILED

    @OneToOne
    @JoinColumn(name = "order_id")
    private Order order;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
