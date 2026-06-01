package com.example.bakerymanaagmentsystem.controller;

import com.example.bakerymanaagmentsystem.dto.CategoryRequest;
import com.example.bakerymanaagmentsystem.model.Category;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.example.bakerymanaagmentsystem.service.CategoryService;

import java.util.List;

@RestController
@RequestMapping("/api")
public class CategoryController {

    @Autowired
    CategoryService service;

    @PostMapping("/category")
    public ResponseEntity<Category> saveCategory(@RequestBody CategoryRequest request){
        return ResponseEntity.ok(service.saveCategory(request));
    }

    @GetMapping("/category")
    public ResponseEntity<List<Category>> getAllCategory(){
        return ResponseEntity.ok(service.getAllCategory());
    }

    @PutMapping("/category/{id}")
    public ResponseEntity<Category> updateCategory(@PathVariable Long id,@RequestBody CategoryRequest request){
            return ResponseEntity.ok(service.updateCategory(id,request));
    }

    @DeleteMapping("/category/{id}")
    public ResponseEntity<String> deleteCategory(@PathVariable Long id) {

        service.deleteCategory(id);
        return ResponseEntity.ok("Category deleted successfully");
    }

}
