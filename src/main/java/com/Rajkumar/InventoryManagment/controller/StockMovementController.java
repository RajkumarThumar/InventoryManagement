package com.Rajkumar.InventoryManagment.controller;

import com.Rajkumar.InventoryManagment.dto.PagedResponse;
import com.Rajkumar.InventoryManagment.dto.StockMovementRequestDTO;
import com.Rajkumar.InventoryManagment.dto.StockMovementResponseDTO;
import com.Rajkumar.InventoryManagment.model.MovementType;
import com.Rajkumar.InventoryManagment.service.StockMovementService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class StockMovementController {

    private final StockMovementService stockMovementService;

    // Listing view: GET /api/products/{productId}/movements
    @GetMapping("/api/products/{productId}/movements")
    public ResponseEntity<PagedResponse<StockMovementResponseDTO>> listByProduct(
            @PathVariable Long productId,
            @RequestParam(required = false) MovementType type,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("date").descending());
        return ResponseEntity.ok(stockMovementService.listByProduct(productId, type, pageable));
    }

    @PostMapping("/api/movements")
    public ResponseEntity<StockMovementResponseDTO> create(@Valid @RequestBody StockMovementRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(stockMovementService.create(request));
    }

    @GetMapping("/api/movements/{id}")
    public ResponseEntity<StockMovementResponseDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(stockMovementService.getById(id));
    }

    @PutMapping("/api/movements/{id}")
    public ResponseEntity<StockMovementResponseDTO> update(@PathVariable Long id,
                                                             @Valid @RequestBody StockMovementRequestDTO request) {
        return ResponseEntity.ok(stockMovementService.update(id, request));
    }

    @DeleteMapping("/api/movements/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        stockMovementService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
