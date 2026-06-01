package com.example.bakerymanaagmentsystem.repo;

import com.example.bakerymanaagmentsystem.model.Inventory;
import com.example.bakerymanaagmentsystem.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface InventoryRepository  extends JpaRepository<Inventory,Long> {

    Optional<Inventory> findByProduct(Product product);
    Optional<Inventory> findByProductId(Long id);

    @Query("SELECT COUNT(i) FROM Inventory i WHERE i.availableStock <= i.minimumStock")
    long countLowStockItems();

}
