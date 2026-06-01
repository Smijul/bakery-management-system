package com.example.bakerymanaagmentsystem.service;

import com.example.bakerymanaagmentsystem.dto.ProductRequest;
import com.example.bakerymanaagmentsystem.dto.ProductResponse;
import com.example.bakerymanaagmentsystem.model.Category;
import com.example.bakerymanaagmentsystem.model.Inventory;
import com.example.bakerymanaagmentsystem.model.Product;
import com.example.bakerymanaagmentsystem.repo.CategoryRepository;
import com.example.bakerymanaagmentsystem.repo.InventoryRepository;
import com.example.bakerymanaagmentsystem.repo.ProductRepository;
import com.example.bakerymanaagmentsystem.util.Constants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
public class ProductService {
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final InventoryRepository inventoryRepository;
    private final FileUploadService fileUploadService;

    public ProductService(
            CategoryRepository categoryRepository,
            ProductRepository productRepository,
            InventoryRepository inventoryRepository,
            FileUploadService fileUploadService
    ) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
        this.inventoryRepository = inventoryRepository;
        this.fileUploadService = fileUploadService;
    }

    @Transactional
    public ProductResponse saveProduct(ProductRequest request, MultipartFile image) {

        productRepository.findByName(request.name())
                .ifPresent(p -> {
                    throw new RuntimeException("Product already exists");
                });

        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new RuntimeException("Category not found"));
        Product product=new Product();
        product.setName(request.name());
        product.setPrice(request.price());
        product.setDescription(request.description());
        product.setCategory(category);
        Product savedProduct= productRepository.save(product);
        if(image != null && !image.isEmpty()){
            String imagePath = fileUploadService.uploadFile(Constants.PRODUCT_FOLDER,savedProduct.getId(), image);
            savedProduct.setImagePath(imagePath);
            savedProduct = productRepository.save(savedProduct);
        }

        Inventory inventory = new Inventory();
        inventory.setProduct(savedProduct);
        inventory.setAvailableStock(request.availableStock());
        inventory.setMinimumStock(request.minimumStock());
        inventoryRepository.save(inventory);

        savedProduct.setAvailable(inventory.getAvailableStock() > 0);


        savedProduct = productRepository.save(savedProduct);

        return mapToResponse(savedProduct);
    }

    public List<ProductResponse> getProducts() {
        return productRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional
    public void deleteProduct(Long id) {

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        Inventory inventory = inventoryRepository.findByProductId(product.getId())
                .orElseThrow(() -> new RuntimeException("Inventory not found"));

        inventoryRepository.delete(inventory);
        productRepository.delete(product);
    }
    @Transactional
    public ProductResponse updateProduct(Long id, ProductRequest request, MultipartFile image) {

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new RuntimeException("Category not found"));

        product.setName(request.name());
        product.setPrice(request.price());
        product.setDescription(request.description());
        product.setCategory(category);

        if (image != null && !image.isEmpty()) {
            String imagePath = fileUploadService.uploadFile(
                    Constants.PRODUCT_FOLDER,
                    product.getId(),
                    image
            );
            product.setImagePath(imagePath);
        }

        Inventory inventory=inventoryRepository.findByProductId(product.getId())
                .orElseThrow(()->new RuntimeException("Inventory not found"));

        inventory.setAvailableStock(request.availableStock());
        inventory.setMinimumStock(request.minimumStock());
        product.setAvailable(inventory.getAvailableStock() > 0);

        return mapToResponse(productRepository.save(product));
    }


    private ProductResponse mapToResponse(Product product) {

        Inventory inventory = inventoryRepository.findByProductId(product.getId())
                .orElse(null);

        int availableStock = inventory != null ? inventory.getAvailableStock() : 0;
        int minimumStock = inventory != null ? inventory.getMinimumStock() : 0;


        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getPrice(),
                product.getDescription(),
                product.isAvailable(),
                product.getCategory() != null ? product.getCategory().getName() : null,
                availableStock,
                minimumStock
        );
    }
}
