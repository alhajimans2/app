package com.agriconnect.repository;

import com.agriconnect.entity.Product;
import com.agriconnect.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findByFarmer(User farmer);
    
    @Query("SELECT DISTINCT p FROM Product p LEFT JOIN FETCH p.farmer")
    List<Product> findAllWithFarmer();
    
    @Query("SELECT DISTINCT p FROM Product p LEFT JOIN FETCH p.farmer WHERE p.category = :category")
    List<Product> findByCategory(@Param("category") String category);
    
    @Query("SELECT DISTINCT p FROM Product p LEFT JOIN FETCH p.farmer WHERE LOWER(p.name) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<Product> findByNameContainingIgnoreCase(@Param("name") String name);
    
    @Query("SELECT DISTINCT p FROM Product p LEFT JOIN FETCH p.farmer WHERE p.available = true")
    List<Product> findByAvailableTrue();
    
    List<Product> findByFarmerAndAvailableTrue(User farmer);
    
    @Query("SELECT COUNT(p) FROM Product p WHERE p.available = true")
    Long countAvailableProducts();
    
    @Query("SELECT COUNT(p) FROM Product p WHERE p.farmer = :farmer AND p.available = true")
    Long countAvailableProductsByFarmer(@Param("farmer") User farmer);
    
    @Query("SELECT p.category, COUNT(p) FROM Product p GROUP BY p.category")
    List<Object[]> countProductsByCategory();
    
    @Query("SELECT p FROM Product p LEFT JOIN FETCH p.farmer ORDER BY p.rating DESC, p.totalReviews DESC")
    List<Product> findTopProducts();
}
