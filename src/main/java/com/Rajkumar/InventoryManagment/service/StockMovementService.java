package com.Rajkumar.InventoryManagment.service;

import com.Rajkumar.InventoryManagment.dto.PagedResponse;
import com.Rajkumar.InventoryManagment.dto.StockMovementRequestDTO;
import com.Rajkumar.InventoryManagment.dto.StockMovementResponseDTO;
import com.Rajkumar.InventoryManagment.exception.ResourceNotFoundException;
import com.Rajkumar.InventoryManagment.model.MovementType;
import com.Rajkumar.InventoryManagment.model.Product;
import com.Rajkumar.InventoryManagment.model.StockMovement;
import com.Rajkumar.InventoryManagment.repository.ProductRepository;
import com.Rajkumar.InventoryManagment.repository.StockMovementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class StockMovementService {

    private final StockMovementRepository stockMovementRepository;
    private final ProductRepository productRepository;
    private final ProductService productService;

    @Transactional
    public StockMovementResponseDTO create(StockMovementRequestDTO request) {
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product not found with id " + request.getProductId()));

        // Edge case: an OUT movement can never drive stock negative.
        if (request.getType() == MovementType.OUT) {
            int currentStock = productService.computeStock(product.getId());
            if (request.getQuantity() > currentStock) {
                throw new IllegalArgumentException(
                        "Cannot remove " + request.getQuantity() + " units — only " + currentStock +
                                " currently in stock for product '" + product.getName() + "'");
            }
        }

        StockMovement movement = StockMovement.builder()
                .type(request.getType())
                .quantity(request.getQuantity())
                .date(request.getDate())
                .product(product)
                .build();
        StockMovement saved = stockMovementRepository.save(movement);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public PagedResponse<StockMovementResponseDTO> listByProduct(Long productId, MovementType type, Pageable pageable) {
        if (!productRepository.existsById(productId)) {
            throw new ResourceNotFoundException("Product not found with id " + productId);
        }
        Page<StockMovement> page = stockMovementRepository.findByProductId(productId, type, pageable);
        return PagedResponse.from(page.map(this::toResponse));
    }

    @Transactional(readOnly = true)
    public StockMovementResponseDTO getById(Long id) {
        return toResponse(findOrThrow(id));
    }

    @Transactional
    public StockMovementResponseDTO update(Long id, StockMovementRequestDTO request) {
        StockMovement movement = findOrThrow(id);
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product not found with id " + request.getProductId()));

        if (request.getType() == MovementType.OUT) {
            // Exclude this movement's own current contribution before re-checking.
            int stockExcludingThis = productService.computeStock(product.getId());
            if (movement.getProduct().getId().equals(product.getId())) {
                stockExcludingThis += movement.getType() == MovementType.IN
                        ? -movement.getQuantity()
                        : movement.getQuantity();
            }
            if (request.getQuantity() > stockExcludingThis) {
                throw new IllegalArgumentException(
                        "Cannot remove " + request.getQuantity() + " units — only " + stockExcludingThis +
                                " would be available for product '" + product.getName() + "'");
            }
        }

        movement.setType(request.getType());
        movement.setQuantity(request.getQuantity());
        movement.setDate(request.getDate());
        movement.setProduct(product);
        return toResponse(stockMovementRepository.save(movement));
    }

    @Transactional
    public void delete(Long id) {
        StockMovement movement = findOrThrow(id);
        stockMovementRepository.delete(movement);
    }

    private StockMovement findOrThrow(Long id) {
        return stockMovementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Stock movement not found with id " + id));
    }

    private StockMovementResponseDTO toResponse(StockMovement m) {
        return StockMovementResponseDTO.builder()
                .id(m.getId())
                .type(m.getType())
                .quantity(m.getQuantity())
                .date(m.getDate())
                .productId(m.getProduct().getId())
                .productName(m.getProduct().getName())
                .createdAt(m.getCreatedAt())
                .build();
    }
}
