package com.example.bakerymanaagmentsystem.controller;

import com.example.bakerymanaagmentsystem.dto.ProductRequest;
import com.example.bakerymanaagmentsystem.dto.ProductResponse;
import com.example.bakerymanaagmentsystem.model.Category;
import com.example.bakerymanaagmentsystem.model.Product;
import com.example.bakerymanaagmentsystem.repo.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.example.bakerymanaagmentsystem.service.ProductService;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    @Autowired
    ProductService service;

    @Autowired
    CategoryRepository categoryRepository;

    @PostMapping
    public ResponseEntity<ProductResponse> saveProduct(
            @RequestPart("product") ProductRequest request,
            @RequestPart(value = "image", required = false) MultipartFile image
            ){
        return ResponseEntity.ok(service.saveProduct(request,image));
    }

    @GetMapping
    public ResponseEntity<List<ProductResponse>> getProducts(){
        return ResponseEntity.ok(service.getProducts());
    }

    @DeleteMapping("/{id}")
    public void deletePoduct(@PathVariable Long id){
        service.deleteProduct(id);
    }

    @PutMapping("/{id}")
        public ResponseEntity<ProductResponse> updateProduct(
            @PathVariable Long id,
            @RequestPart("product") ProductRequest request,
            @RequestPart(value = "image", required = false) MultipartFile image
    ) {
        ProductResponse updatedProduct = service.updateProduct(id, request, image);
        return ResponseEntity.ok(updatedProduct);
    }



}
