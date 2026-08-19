package com.Rajkumar.InventoryManagment.dto;

import com.Rajkumar.InventoryManagment.model.MovementType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StockMovementRequestDTO {

    @NotNull(message = "type is required (IN or OUT)")
    private MovementType type;

    @NotNull(message = "quantity is required")
    @Min(value = 1, message = "quantity must be at least 1")
    private Integer quantity;

    @NotNull(message = "date is required (yyyy-MM-dd)")
    private LocalDate date;

    @NotNull(message = "productId is required")
    private Long productId;
}
