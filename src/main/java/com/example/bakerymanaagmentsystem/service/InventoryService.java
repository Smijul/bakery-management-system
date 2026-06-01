package com.example.bakerymanaagmentsystem.service;

import com.example.bakerymanaagmentsystem.dto.InventoryRequest;
import com.example.bakerymanaagmentsystem.dto.InventoryResponse;
import com.example.bakerymanaagmentsystem.model.Inventory;
import com.example.bakerymanaagmentsystem.model.Product;
import com.example.bakerymanaagmentsystem.repo.InventoryRepository;
import com.example.bakerymanaagmentsystem.repo.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class InventoryService {

    private final InventoryRepository inventoryRepository;

    private final ProductRepository productRepository;

    public InventoryService(
            InventoryRepository inventoryRepository,
            ProductRepository productRepository
    ){
        this.inventoryRepository=inventoryRepository;
        this.productRepository=productRepository;
    }


    // 📄 GET ALL
   public List<InventoryResponse> getAll(){
        List<InventoryResponse> responses=inventoryRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
        return responses;
   }

    // 🔍 GET BY ID
    public InventoryResponse getById(Long id) {
        Inventory inventory = inventoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Inventory not found"));

        return mapToResponse(inventory);
    }

    // ❌ DELETE
    @Transactional
    public void deleteProduct(Long id) {

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        Inventory inventory = inventoryRepository.findByProductId(product.getId())
                .orElseThrow(() -> new RuntimeException("Inventory not found"));

        inventoryRepository.delete(inventory);
        productRepository.delete(product);
    }

    // ✏ UPDATE
    public InventoryResponse update(Long id, InventoryRequest request) {

        Inventory inventory = inventoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Inventory not found"));

        inventory.setAvailableStock(request.availableStock());
        inventory.setMinimumStock(request.minimumStock());

        Product product=inventory.getProduct();
        product.setAvailable(inventory.getAvailableStock()>0);

        return mapToResponse(inventoryRepository.save(inventory));
    }

    private InventoryResponse mapToResponse(Inventory inventory) {
        return new InventoryResponse(
                inventory.getId(),
                inventory.getProduct().getId(),
                inventory.getAvailableStock(),
                inventory.getMinimumStock()
        );
    }

}
