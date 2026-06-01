package com.example.bakerymanaagmentsystem.service;

import com.example.bakerymanaagmentsystem.dto.CategoryRequest;
import com.example.bakerymanaagmentsystem.model.Category;
import org.springframework.beans.factory.annotation.Autowired;
import com.example.bakerymanaagmentsystem.repo.CategoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryService {

    @Autowired
    private CategoryRepository categoryRepository;
    public Category saveCategory(CategoryRequest request) {
        Category category=new Category();
        category.setName(request.name());
        return  categoryRepository.save(category);
    }

    public List<Category> getAllCategory() {
        return categoryRepository.findAll();
    }

    public Category  updateCategory(Long id, CategoryRequest request) {
        Category category=categoryRepository.findById(id)
                .orElseThrow(()->new RuntimeException("Category Not Found"));
        category.setName(request.name());
        return categoryRepository.save(category);
    }

    public void deleteCategory(Long id) {

        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Category not found"));

        categoryRepository.delete(category);
    }
}
