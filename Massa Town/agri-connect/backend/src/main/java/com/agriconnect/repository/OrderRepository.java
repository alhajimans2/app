package com.agriconnect.repository;

import com.agriconnect.entity.Order;
import com.agriconnect.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    Optional<Order> findByOrderNumber(String orderNumber);
    List<Order> findByBuyer(User buyer);
    List<Order> findByProduct_Farmer(User farmer);
    List<Order> findByBuyerOrderByCreatedAtDesc(User buyer);
    List<Order> findByProduct_FarmerOrderByCreatedAtDesc(User farmer);
    
    @Query("SELECT COUNT(o) FROM Order o WHERE o.status = :status")
    Long countByStatus(@Param("status") Order.OrderStatus status);
    
    @Query("SELECT SUM(o.totalAmount) FROM Order o WHERE o.status = 'DELIVERED'")
    BigDecimal getTotalSales();
    
    @Query("SELECT SUM(o.totalAmount) FROM Order o WHERE o.product.farmer = :farmer AND o.status = 'DELIVERED'")
    BigDecimal getTotalSalesByFarmer(@Param("farmer") User farmer);
    
    @Query("SELECT AVG(o.totalAmount) FROM Order o WHERE o.status = 'DELIVERED'")
    BigDecimal getAverageOrderValue();
    
    @Query("SELECT o FROM Order o WHERE o.createdAt >= :since ORDER BY o.createdAt DESC")
    List<Order> findRecentOrders(@Param("since") LocalDateTime since);
    
    @Query("SELECT o FROM Order o WHERE o.product.farmer = :farmer AND o.createdAt >= :since ORDER BY o.createdAt DESC")
    List<Order> findRecentOrdersByFarmer(@Param("farmer") User farmer, @Param("since") LocalDateTime since);
    
    @Query("SELECT o FROM Order o WHERE o.buyer = :buyer AND o.createdAt >= :since ORDER BY o.createdAt DESC")
    List<Order> findRecentOrdersByBuyer(@Param("buyer") User buyer, @Param("since") LocalDateTime since);
}
