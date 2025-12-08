package com.agriconnect.service;

import com.agriconnect.dto.ProductDTO;
import com.agriconnect.entity.Product;
import com.agriconnect.entity.User;
import com.agriconnect.exception.EntityNotFoundException;
import com.agriconnect.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductService {
    
    private final ProductRepository productRepository;
    private final ModelMapper modelMapper;
    
    public ProductDTO createProduct(ProductDTO productDTO, User farmer) {
        Product product = modelMapper.map(productDTO, Product.class);
        product.setFarmer(farmer);
        Product saved = productRepository.save(product);
        log.info("Product created: {}", saved.getId());
        return mapToDTO(saved);
    }
    
    public ProductDTO updateProduct(Long id, ProductDTO productDTO) {
        Product product = productRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Product not found with id: " + id));
        
        modelMapper.map(productDTO, product);
        Product updated = productRepository.save(product);
        log.info("Product updated: {}", id);
        return mapToDTO(updated);
    }
    
    public ProductDTO getProductById(Long id) {
        Product product = productRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Product not found with id: " + id));
        return mapToDTO(product);
    }
    
    public List<ProductDTO> getAllProducts() {
        return productRepository.findAllWithFarmer().stream()
            .map(this::mapToDTO)
            .collect(Collectors.toList());
    }
    
    public List<ProductDTO> getAvailableProducts() {
        return productRepository.findByAvailableTrue().stream()
            .map(this::mapToDTO)
            .collect(Collectors.toList());
    }
    
    public List<ProductDTO> getProductsByCategory(String category) {
        return productRepository.findByCategory(category).stream()
            .map(this::mapToDTO)
            .collect(Collectors.toList());
    }
    
    public List<ProductDTO> searchProducts(String keyword) {
        return productRepository.findByNameContainingIgnoreCase(keyword).stream()
            .map(this::mapToDTO)
            .collect(Collectors.toList());
    }
    
    public List<ProductDTO> getFarmerProducts(User farmer) {
        return productRepository.findByFarmer(farmer).stream()
            .map(this::mapToDTO)
            .collect(Collectors.toList());
    }
    
    public void deleteProduct(Long id) {
        productRepository.deleteById(id);
        log.info("Product deleted: {}", id);
    }

    private ProductDTO mapToDTO(Product product) {
        ProductDTO dto = modelMapper.map(product, ProductDTO.class);
        if (product.getFarmer() != null) {
            dto.setFarmerId(product.getFarmer().getId());
            // Map farmer information to DTO
            dto.setFarmer(modelMapper.map(product.getFarmer(), com.agriconnect.dto.UserDTO.class));
        }
        return dto;
    }
}
