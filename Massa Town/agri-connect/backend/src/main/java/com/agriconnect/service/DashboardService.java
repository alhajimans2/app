package com.agriconnect.service;

import com.agriconnect.dto.DashboardStatsDTO;
import com.agriconnect.entity.Order;
import com.agriconnect.entity.Product;
import com.agriconnect.entity.User;
import com.agriconnect.entity.UserType;
import com.agriconnect.repository.OrderRepository;
import com.agriconnect.repository.ProductRepository;
import com.agriconnect.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class DashboardService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public DashboardStatsDTO getDashboardStats(Authentication authentication) {
        User currentUser = getCurrentUser(authentication);
        boolean isFarmer = currentUser.getUserType() == UserType.FARMER;
        boolean isAdmin = currentUser.getUserType() == UserType.ADMIN;

        DashboardStatsDTO.DashboardStatsDTOBuilder builder = DashboardStatsDTO.builder();

        if (isAdmin) {
            // Admin sees all stats
            builder.totalSales(orderRepository.getTotalSales() != null ? orderRepository.getTotalSales() : BigDecimal.ZERO)
                    .totalOrders(orderRepository.count())
                    .pendingOrders(orderRepository.countByStatus(Order.OrderStatus.PENDING))
                    .confirmedOrders(orderRepository.countByStatus(Order.OrderStatus.CONFIRMED))
                    .shippedOrders(orderRepository.countByStatus(Order.OrderStatus.SHIPPED))
                    .deliveredOrders(orderRepository.countByStatus(Order.OrderStatus.DELIVERED))
                    .cancelledOrders(orderRepository.countByStatus(Order.OrderStatus.CANCELLED))
                    .totalProducts(productRepository.count())
                    .availableProducts(productRepository.countAvailableProducts() != null ? productRepository.countAvailableProducts() : 0L)
                    .totalCustomers(userRepository.countByUserType(UserType.BUYER))
                    .newCustomers(userRepository.countByUserTypeAndCreatedAtAfter(UserType.BUYER, LocalDateTime.now().minusDays(30)))
                    .averageOrderValue(orderRepository.getAverageOrderValue() != null ? 
                            orderRepository.getAverageOrderValue().setScale(2, RoundingMode.HALF_UP) : BigDecimal.ZERO);
        } else if (isFarmer) {
            // Farmer sees only their stats
            BigDecimal farmerSales = orderRepository.getTotalSalesByFarmer(currentUser) != null ? 
                    orderRepository.getTotalSalesByFarmer(currentUser) : BigDecimal.ZERO;
            
            List<Order> farmerOrders = orderRepository.findByProduct_Farmer(currentUser);
            
            builder.totalSales(farmerSales)
                    .totalOrders((long) farmerOrders.size())
                    .pendingOrders(farmerOrders.stream().filter(o -> o.getStatus() == Order.OrderStatus.PENDING).count())
                    .confirmedOrders(farmerOrders.stream().filter(o -> o.getStatus() == Order.OrderStatus.CONFIRMED).count())
                    .shippedOrders(farmerOrders.stream().filter(o -> o.getStatus() == Order.OrderStatus.SHIPPED).count())
                    .deliveredOrders(farmerOrders.stream().filter(o -> o.getStatus() == Order.OrderStatus.DELIVERED).count())
                    .cancelledOrders(farmerOrders.stream().filter(o -> o.getStatus() == Order.OrderStatus.CANCELLED).count())
                    .totalProducts((long) productRepository.findByFarmer(currentUser).size())
                    .availableProducts(productRepository.countAvailableProductsByFarmer(currentUser))
                    .totalCustomers(null)
                    .newCustomers(null)
                    .averageOrderValue(farmerSales.compareTo(BigDecimal.ZERO) > 0 && farmerOrders.size() > 0 ? 
                            farmerSales.divide(BigDecimal.valueOf(farmerOrders.size()), 2, RoundingMode.HALF_UP) : BigDecimal.ZERO);
        } else {
            // Buyer sees their order stats
            List<Order> buyerOrders = orderRepository.findByBuyer(currentUser);
            BigDecimal buyerTotal = buyerOrders.stream()
                    .filter(o -> o.getStatus() == Order.OrderStatus.DELIVERED)
                    .map(Order::getTotalAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            builder.totalSales(buyerTotal)
                    .totalOrders((long) buyerOrders.size())
                    .pendingOrders(buyerOrders.stream().filter(o -> o.getStatus() == Order.OrderStatus.PENDING).count())
                    .confirmedOrders(buyerOrders.stream().filter(o -> o.getStatus() == Order.OrderStatus.CONFIRMED).count())
                    .shippedOrders(buyerOrders.stream().filter(o -> o.getStatus() == Order.OrderStatus.SHIPPED).count())
                    .deliveredOrders(buyerOrders.stream().filter(o -> o.getStatus() == Order.OrderStatus.DELIVERED).count())
                    .cancelledOrders(buyerOrders.stream().filter(o -> o.getStatus() == Order.OrderStatus.CANCELLED).count())
                    .totalProducts(null)
                    .availableProducts(null)
                    .totalCustomers(null)
                    .newCustomers(null)
                    .averageOrderValue(buyerTotal.compareTo(BigDecimal.ZERO) > 0 && buyerOrders.size() > 0 ? 
                            buyerTotal.divide(BigDecimal.valueOf(buyerOrders.size()), 2, RoundingMode.HALF_UP) : BigDecimal.ZERO);
        }

        // Recent orders
        List<Order> recentOrders = getRecentOrders(currentUser, isAdmin, isFarmer, 10);
        builder.recentOrders(recentOrders.stream()
                .map(this::orderToMap)
                .collect(Collectors.toList()));

        // Top products
        List<Product> topProducts = isAdmin || isFarmer ? 
                productRepository.findTopProducts().stream().limit(5).collect(Collectors.toList()) :
                Collections.emptyList();
        builder.topProducts(topProducts.stream()
                .map(this::productToMap)
                .collect(Collectors.toList()));

        // Orders by status
        Map<String, Long> ordersByStatus = new HashMap<>();
        if (isAdmin) {
            ordersByStatus.put("PENDING", orderRepository.countByStatus(Order.OrderStatus.PENDING));
            ordersByStatus.put("CONFIRMED", orderRepository.countByStatus(Order.OrderStatus.CONFIRMED));
            ordersByStatus.put("SHIPPED", orderRepository.countByStatus(Order.OrderStatus.SHIPPED));
            ordersByStatus.put("DELIVERED", orderRepository.countByStatus(Order.OrderStatus.DELIVERED));
            ordersByStatus.put("CANCELLED", orderRepository.countByStatus(Order.OrderStatus.CANCELLED));
        } else {
            List<Order> userOrders = isFarmer ? 
                    orderRepository.findByProduct_Farmer(currentUser) : 
                    orderRepository.findByBuyer(currentUser);
            ordersByStatus.put("PENDING", userOrders.stream().filter(o -> o.getStatus() == Order.OrderStatus.PENDING).count());
            ordersByStatus.put("CONFIRMED", userOrders.stream().filter(o -> o.getStatus() == Order.OrderStatus.CONFIRMED).count());
            ordersByStatus.put("SHIPPED", userOrders.stream().filter(o -> o.getStatus() == Order.OrderStatus.SHIPPED).count());
            ordersByStatus.put("DELIVERED", userOrders.stream().filter(o -> o.getStatus() == Order.OrderStatus.DELIVERED).count());
            ordersByStatus.put("CANCELLED", userOrders.stream().filter(o -> o.getStatus() == Order.OrderStatus.CANCELLED).count());
        }
        builder.ordersByStatus(ordersByStatus);

        // Products by category
        Map<String, Long> productsByCategory = new HashMap<>();
        if (isAdmin || isFarmer) {
            List<Object[]> categoryCounts = productRepository.countProductsByCategory();
            for (Object[] row : categoryCounts) {
                productsByCategory.put((String) row[0], (Long) row[1]);
            }
        }
        builder.productsByCategory(productsByCategory);

        DashboardStatsDTO dto = builder.build();
        normalizeStats(dto);
        return dto;
    }

    private void normalizeStats(DashboardStatsDTO dto) {
        if (dto.getTotalSales() == null) dto.setTotalSales(BigDecimal.ZERO);
        if (dto.getAverageOrderValue() == null) dto.setAverageOrderValue(BigDecimal.ZERO);

        if (dto.getTotalOrders() == null) dto.setTotalOrders(0L);
        if (dto.getPendingOrders() == null) dto.setPendingOrders(0L);
        if (dto.getConfirmedOrders() == null) dto.setConfirmedOrders(0L);
        if (dto.getShippedOrders() == null) dto.setShippedOrders(0L);
        if (dto.getDeliveredOrders() == null) dto.setDeliveredOrders(0L);
        if (dto.getCancelledOrders() == null) dto.setCancelledOrders(0L);
        if (dto.getTotalProducts() == null) dto.setTotalProducts(0L);
        if (dto.getAvailableProducts() == null) dto.setAvailableProducts(0L);
        if (dto.getTotalCustomers() == null) dto.setTotalCustomers(0L);
        if (dto.getNewCustomers() == null) dto.setNewCustomers(0L);

        if (dto.getRecentOrders() == null) dto.setRecentOrders(Collections.emptyList());
        if (dto.getTopProducts() == null) dto.setTopProducts(Collections.emptyList());
        if (dto.getOrdersByStatus() == null) dto.setOrdersByStatus(Collections.emptyMap());
        if (dto.getProductsByCategory() == null) dto.setProductsByCategory(Collections.emptyMap());
    }

    public Map<String, Object> getSalesChartData(int days, Authentication authentication) {
        User currentUser = getCurrentUser(authentication);
        boolean isAdmin = currentUser.getUserType() == UserType.ADMIN;
        boolean isFarmer = currentUser.getUserType() == UserType.FARMER;

        LocalDateTime since = LocalDateTime.now().minusDays(days);
        List<Order> orders = isAdmin ? 
                orderRepository.findRecentOrders(since) :
                isFarmer ? 
                        orderRepository.findRecentOrdersByFarmer(currentUser, since) :
                        orderRepository.findRecentOrdersByBuyer(currentUser, since);

        Map<String, BigDecimal> dailySales = new TreeMap<>();
        for (Order order : orders) {
            if (order.getStatus() == Order.OrderStatus.DELIVERED) {
                String dateKey = order.getCreatedAt().toLocalDate().toString();
                dailySales.put(dateKey, dailySales.getOrDefault(dateKey, BigDecimal.ZERO).add(order.getTotalAmount()));
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("labels", new ArrayList<>(dailySales.keySet()));
        result.put("data", dailySales.values().stream()
                .map(bd -> bd.setScale(2, RoundingMode.HALF_UP).doubleValue())
                .collect(Collectors.toList()));
        result.put("total", dailySales.values().stream()
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP));

        return result;
    }

    public Map<String, Object> getProductsByCategoryData(Authentication authentication) {
        User currentUser = getCurrentUser(authentication);
        boolean isAdmin = currentUser.getUserType() == UserType.ADMIN;
        boolean isFarmer = currentUser.getUserType() == UserType.FARMER;

        if (!isAdmin && !isFarmer) {
            return Map.of("labels", List.of(), "data", List.of());
        }

        List<Object[]> categoryCounts = productRepository.countProductsByCategory();
        List<String> labels = new ArrayList<>();
        List<Long> data = new ArrayList<>();

        for (Object[] row : categoryCounts) {
            labels.add((String) row[0]);
            data.add((Long) row[1]);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("labels", labels);
        result.put("data", data);
        return result;
    }

    public Map<String, Object> getOrdersStatusData(Authentication authentication) {
        User currentUser = getCurrentUser(authentication);
        boolean isAdmin = currentUser.getUserType() == UserType.ADMIN;
        boolean isFarmer = currentUser.getUserType() == UserType.FARMER;

        Map<String, Long> statusCounts = new HashMap<>();
        if (isAdmin) {
            statusCounts.put("PENDING", orderRepository.countByStatus(Order.OrderStatus.PENDING));
            statusCounts.put("CONFIRMED", orderRepository.countByStatus(Order.OrderStatus.CONFIRMED));
            statusCounts.put("SHIPPED", orderRepository.countByStatus(Order.OrderStatus.SHIPPED));
            statusCounts.put("DELIVERED", orderRepository.countByStatus(Order.OrderStatus.DELIVERED));
            statusCounts.put("CANCELLED", orderRepository.countByStatus(Order.OrderStatus.CANCELLED));
        } else {
            List<Order> userOrders = isFarmer ? 
                    orderRepository.findByProduct_Farmer(currentUser) : 
                    orderRepository.findByBuyer(currentUser);
            statusCounts.put("PENDING", userOrders.stream().filter(o -> o.getStatus() == Order.OrderStatus.PENDING).count());
            statusCounts.put("CONFIRMED", userOrders.stream().filter(o -> o.getStatus() == Order.OrderStatus.CONFIRMED).count());
            statusCounts.put("SHIPPED", userOrders.stream().filter(o -> o.getStatus() == Order.OrderStatus.SHIPPED).count());
            statusCounts.put("DELIVERED", userOrders.stream().filter(o -> o.getStatus() == Order.OrderStatus.DELIVERED).count());
            statusCounts.put("CANCELLED", userOrders.stream().filter(o -> o.getStatus() == Order.OrderStatus.CANCELLED).count());
        }

        Map<String, Object> result = new HashMap<>();
        result.put("labels", new ArrayList<>(statusCounts.keySet()));
        result.put("data", new ArrayList<>(statusCounts.values()));
        return result;
    }

    public Map<String, Object> getRecentActivity(int limit, Authentication authentication) {
        User currentUser = getCurrentUser(authentication);
        boolean isAdmin = currentUser.getUserType() == UserType.ADMIN;
        boolean isFarmer = currentUser.getUserType() == UserType.FARMER;

        List<Order> recentOrders = getRecentOrders(currentUser, isAdmin, isFarmer, limit);

        List<Map<String, Object>> activities = recentOrders.stream()
                .map(order -> {
                    Map<String, Object> activity = new HashMap<>();
                    activity.put("type", "ORDER");
                    activity.put("message", String.format("Order %s - %s", order.getOrderNumber(), order.getStatus()));
                    activity.put("timestamp", order.getCreatedAt());
                    activity.put("orderId", order.getId());
                    return activity;
                })
                .collect(Collectors.toList());

        Map<String, Object> result = new HashMap<>();
        result.put("activities", activities);
        result.put("total", activities.size());
        return result;
    }

    private List<Order> getRecentOrders(User user, boolean isAdmin, boolean isFarmer, int limit) {
        LocalDateTime since = LocalDateTime.now().minusDays(30);
        List<Order> orders;
        
        if (isAdmin) {
            orders = orderRepository.findRecentOrders(since);
        } else if (isFarmer) {
            orders = orderRepository.findRecentOrdersByFarmer(user, since);
        } else {
            orders = orderRepository.findRecentOrdersByBuyer(user, since);
        }
        
        return orders.stream()
                .sorted(Comparator.comparing(Order::getCreatedAt).reversed())
                .limit(limit)
                .collect(Collectors.toList());
    }

    private Map<String, Object> orderToMap(Order order) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", order.getId());
        map.put("orderNumber", order.getOrderNumber());
        map.put("status", order.getStatus().toString());
        map.put("totalAmount", order.getTotalAmount());
        map.put("quantity", order.getQuantity());
        map.put("createdAt", order.getCreatedAt());
        map.put("productName", order.getProduct().getName());
        return map;
    }

    private Map<String, Object> productToMap(Product product) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", product.getId());
        map.put("name", product.getName());
        map.put("category", product.getCategory());
        map.put("price", product.getPrice());
        map.put("rating", product.getRating());
        map.put("totalReviews", product.getTotalReviews());
        return map;
    }

    private User getCurrentUser(Authentication authentication) {
        String identifier = authentication.getName();
        return userRepository.findByPhoneNumber(identifier)
                .orElseGet(() -> userRepository.findByEmail(identifier)
                        .orElseThrow(() -> new RuntimeException("User not found")));
    }
}

