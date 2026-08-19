package com.Rajkumar.InventoryManagment.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductRequestDTO {

    @NotBlank(message = "name is required")
    @Size(max = 150, message = "name must be at most 150 characters")
    private String name;

    @NotBlank(message = "sku is required")
    @Size(max = 50, message = "sku must be at most 50 characters")
    private String sku;

    @NotBlank(message = "category is required")
    @Size(max = 80, message = "category must be at most 80 characters")
    private String category;

    @NotNull(message = "reorderLevel is required")
    @Min(value = 0, message = "reorderLevel cannot be negative")
    private Integer reorderLevel;
}
