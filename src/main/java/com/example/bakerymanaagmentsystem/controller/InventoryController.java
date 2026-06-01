package com.example.bakerymanaagmentsystem.controller;

import com.example.bakerymanaagmentsystem.dto.InventoryRequest;
import com.example.bakerymanaagmentsystem.dto.InventoryResponse;
import com.example.bakerymanaagmentsystem.service.InventoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private final InventoryService service;
    public InventoryController(InventoryService service){
        this.service=service;
    }


    // 📄 GET ALL
    @GetMapping
    public ResponseEntity<List<InventoryResponse>> getAll() {
        return ResponseEntity.ok(service.getAll());
    }

    // 🔍 GET BY ID
    @GetMapping("/{id}")
    public ResponseEntity<InventoryResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }

    // ✏ UPDATE
    @PutMapping("/{id}")
    public ResponseEntity<InventoryResponse> update(
            @PathVariable Long id,
            @RequestBody InventoryRequest request) {

        if (request.availableStock() < 0) {
            throw new RuntimeException("Stock cannot be negative");
        }

        return ResponseEntity.ok(service.update(id, request));
    }

}
