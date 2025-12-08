package com.agriconnect.controller;

import com.agriconnect.dto.DashboardStatsDTO;
import com.agriconnect.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/dashboard")
@RequiredArgsConstructor
@Tag(name = "Dashboard", description = "Dashboard analytics and statistics endpoints")
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/stats")
    @Operation(summary = "Get dashboard statistics")
    public ResponseEntity<DashboardStatsDTO> getDashboardStats(Authentication authentication) {
        DashboardStatsDTO stats = dashboardService.getDashboardStats(authentication);
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/sales-chart")
    @Operation(summary = "Get sales chart data")
    public ResponseEntity<Map<String, Object>> getSalesChartData(
            @RequestParam(defaultValue = "30") int days,
            Authentication authentication) {
        Map<String, Object> chartData = dashboardService.getSalesChartData(days, authentication);
        return ResponseEntity.ok(chartData);
    }

    @GetMapping("/products-chart")
    @Operation(summary = "Get products by category chart data")
    public ResponseEntity<Map<String, Object>> getProductsChartData(Authentication authentication) {
        Map<String, Object> chartData = dashboardService.getProductsByCategoryData(authentication);
        return ResponseEntity.ok(chartData);
    }

    @GetMapping("/orders-chart")
    @Operation(summary = "Get orders status chart data")
    public ResponseEntity<Map<String, Object>> getOrdersChartData(Authentication authentication) {
        Map<String, Object> chartData = dashboardService.getOrdersStatusData(authentication);
        return ResponseEntity.ok(chartData);
    }

    @GetMapping("/recent-activity")
    @Operation(summary = "Get recent activity")
    public ResponseEntity<Map<String, Object>> getRecentActivity(
            @RequestParam(defaultValue = "10") int limit,
            Authentication authentication) {
        Map<String, Object> activity = dashboardService.getRecentActivity(limit, authentication);
        return ResponseEntity.ok(activity);
    }
}

