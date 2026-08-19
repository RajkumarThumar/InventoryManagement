package com.Rajkumar.InventoryManagment.dto;

import com.Rajkumar.InventoryManagment.model.MovementType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StockMovementResponseDTO {
    private Long id;
    private MovementType type;
    private Integer quantity;
    private LocalDate date;
    private Long productId;
    private String productName;
    private Instant createdAt;
}
