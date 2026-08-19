package com.Rajkumar.InventoryManagment.service;

import com.Rajkumar.InventoryManagment.dto.PagedResponse;
import com.Rajkumar.InventoryManagment.dto.ProductRequestDTO;
import com.Rajkumar.InventoryManagment.dto.ProductResponseDTO;
import com.Rajkumar.InventoryManagment.exception.DuplicateResourceException;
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
import com.Rajkumar.InventoryManagment.repository.ProductSpecifications;
import org.springframework.data.jpa.domain.Specification;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final StockMovementRepository stockMovementRepository;

    @Transactional
    public ProductResponseDTO create(ProductRequestDTO request) {
        if (productRepository.existsBySkuIgnoreCase(request.getSku())) {
            throw new DuplicateResourceException("A product with SKU '" + request.getSku() + "' already exists");
        }
        Product product = Product.builder()
                .name(request.getName().trim())
                .sku(request.getSku().trim())
                .category(request.getCategory().trim())
                .reorderLevel(request.getReorderLevel())
                .build();
        Product saved = productRepository.save(product);
        return toResponse(saved, 0);
    }

    @Transactional(readOnly = true)
    public PagedResponse<ProductResponseDTO> list(String category, String search, Pageable pageable) {
        Specification<Product> spec = ProductSpecifications.build(category, search);
        Page<Product> page = productRepository.findAll(spec, pageable);
        Page<ProductResponseDTO> mapped = page.map(p -> toResponse(p, computeStock(p.getId())));
        return PagedResponse.from(mapped);
    }

    @Transactional(readOnly = true)
    public ProductResponseDTO getById(Long id) {
        Product product = findOrThrow(id);
        return toResponse(product, computeStock(id));
    }

    @Transactional
    public ProductResponseDTO update(Long id, ProductRequestDTO request) {
        Product product = findOrThrow(id);

        productRepository.findBySkuIgnoreCase(request.getSku()).ifPresent(existing -> {
            if (!existing.getId().equals(id)) {
                throw new DuplicateResourceException("A product with SKU '" + request.getSku() + "' already exists");
            }
        });

        product.setName(request.getName().trim());
        product.setSku(request.getSku().trim());
        product.setCategory(request.getCategory().trim());
        product.setReorderLevel(request.getReorderLevel());
        Product saved = productRepository.save(product);
        return toResponse(saved, computeStock(id));
    }

    @Transactional
    public void delete(Long id) {
        Product product = findOrThrow(id);
        productRepository.delete(product);
    }

    private Product findOrThrow(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id " + id));
    }

    /**
     * Edge case: current stock is not stored directly, it's derived from the
     * full movement history — sum(IN) - sum(OUT). Recomputed on every read so
     * it can never drift out of sync with the movement ledger.
     */
    int computeStock(Long productId) {
        return stockMovementRepository.findAllByProductId(productId).stream()
                .mapToInt(m -> m.getType() == MovementType.IN ? m.getQuantity() : -m.getQuantity())
                .sum();
    }

    private ProductResponseDTO toResponse(Product p, int currentStock) {
        return ProductResponseDTO.builder()
                .id(p.getId())
                .name(p.getName())
                .sku(p.getSku())
                .category(p.getCategory())
                .reorderLevel(p.getReorderLevel())
                .currentStock(currentStock)
                .belowReorderLevel(currentStock < p.getReorderLevel())
                .createdAt(p.getCreatedAt())
                .updatedAt(p.getUpdatedAt())
                .build();
    }

    private String blankToNull(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }
}
