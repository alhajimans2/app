package com.agriconnect.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardStatsDTO {
    private BigDecimal totalSales;
    private Long totalOrders;
    private Long pendingOrders;
    private Long confirmedOrders;
    private Long shippedOrders;
    private Long deliveredOrders;
    private Long cancelledOrders;
    private Long totalProducts;
    private Long availableProducts;
    private Long totalCustomers;
    private Long newCustomers;
    private BigDecimal averageOrderValue;
    private List<Map<String, Object>> recentOrders;
    private List<Map<String, Object>> topProducts;
    private Map<String, Long> ordersByStatus;
    private Map<String, Long> productsByCategory;
}

