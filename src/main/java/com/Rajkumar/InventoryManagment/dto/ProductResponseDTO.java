package com.Rajkumar.InventoryManagment.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductResponseDTO {
    private Long id;
    private String name;
    private String sku;
    private String category;
    private Integer reorderLevel;
    private Integer currentStock;
    private boolean belowReorderLevel;
    private Instant createdAt;
    private Instant updatedAt;
}
