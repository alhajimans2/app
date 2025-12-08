package com.agriconnect.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ProductDTO {
    private Long id;
    private String name;
    private String description;
    private String category;
    private BigDecimal price;
    private String unit;
    private Integer quantity;
    private Integer minimumOrder;
    private String imageUrl;
    private Boolean available;
    private LocalDateTime harvestDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Integer rating;
    private Integer totalReviews;
    private Long farmerId;
    private UserDTO farmer;
}
