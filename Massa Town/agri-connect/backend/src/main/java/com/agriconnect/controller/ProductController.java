package com.agriconnect.controller;

import com.agriconnect.dto.ProductDTO;
import com.agriconnect.entity.User;
import com.agriconnect.exception.EntityNotFoundException;
import com.agriconnect.repository.UserRepository;
import com.agriconnect.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;
    private final UserRepository userRepository;

    @GetMapping
    public ResponseEntity<List<ProductDTO>> getAllProducts() {
        return ResponseEntity.ok(productService.getAllProducts());
    }

    @GetMapping("/available")
    public ResponseEntity<List<ProductDTO>> getAvailableProducts() {
        return ResponseEntity.ok(productService.getAvailableProducts());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductDTO> getProductById(@PathVariable Long id) {
        return ResponseEntity.ok(productService.getProductById(id));
    }

    @GetMapping("/search")
    public ResponseEntity<List<ProductDTO>> searchProducts(@RequestParam String keyword) {
        if (!StringUtils.hasText(keyword)) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(productService.searchProducts(keyword));
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<List<ProductDTO>> getProductsByCategory(@PathVariable String category) {
        return ResponseEntity.ok(productService.getProductsByCategory(category));
    }

    @GetMapping("/farmer/{farmerId}")
    public ResponseEntity<List<ProductDTO>> getFarmerProducts(@PathVariable Long farmerId) {
        User farmer = resolveFarmer(farmerId);
        return ResponseEntity.ok(productService.getFarmerProducts(farmer));
    }

    @PostMapping
    public ResponseEntity<ProductDTO> createProduct(@Valid @RequestBody ProductDTO productDTO) {
        if (productDTO.getFarmerId() == null) {
            throw new IllegalArgumentException("farmerId is required to create a product");
        }
        User farmer = resolveFarmer(productDTO.getFarmerId());
        ProductDTO created = productService.createProduct(productDTO, farmer);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductDTO> updateProduct(@PathVariable Long id, @Valid @RequestBody ProductDTO productDTO) {
        ProductDTO updated = productService.updateProduct(id, productDTO);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }

    private User resolveFarmer(Long farmerId) {
        return userRepository.findById(farmerId)
            .orElseThrow(() -> new EntityNotFoundException("Farmer not found with id: " + farmerId));
    }
}