package com.Rajkumar.InventoryManagment.service;
// Stretch goal: Unit tests for core business logic.
import com.Rajkumar.InventoryManagment.dto.ProductResponseDTO;
import com.Rajkumar.InventoryManagment.model.MovementType;
import com.Rajkumar.InventoryManagment.model.Product;
import com.Rajkumar.InventoryManagment.model.StockMovement;
import com.Rajkumar.InventoryManagment.repository.ProductRepository;
import com.Rajkumar.InventoryManagment.repository.StockMovementRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private StockMovementRepository stockMovementRepository;

    @InjectMocks
    private ProductService productService;

    private Product sampleProduct() {
        return Product.builder()
                .id(1L)
                .name("Widget")
                .sku("WID-001")
                .category("Hardware")
                .reorderLevel(10)
                .build();
    }

    @Test
    void computeStock_sumsInMinusOut() {
        List<StockMovement> movements = List.of(
                StockMovement.builder().type(MovementType.IN).quantity(50).date(LocalDate.now()).build(),
                StockMovement.builder().type(MovementType.OUT).quantity(15).date(LocalDate.now()).build(),
                StockMovement.builder().type(MovementType.IN).quantity(5).date(LocalDate.now()).build()
        );
        when(stockMovementRepository.findAllByProductId(1L)).thenReturn(movements);

        int stock = productService.computeStock(1L);

        assertThat(stock).isEqualTo(40); // 50 - 15 + 5
    }

    @Test
    void computeStock_noMovements_isZero() {
        when(stockMovementRepository.findAllByProductId(1L)).thenReturn(List.of());

        assertThat(productService.computeStock(1L)).isZero();
    }

    @Test
    void getById_flagsProductBelowReorderLevel() {
        Product product = sampleProduct(); // reorderLevel = 10
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(stockMovementRepository.findAllByProductId(1L)).thenReturn(List.of(
                StockMovement.builder().type(MovementType.IN).quantity(4).date(LocalDate.now()).build()
        ));

        ProductResponseDTO response = productService.getById(1L);

        assertThat(response.getCurrentStock()).isEqualTo(4);
        assertThat(response.isBelowReorderLevel()).isTrue();
    }

    @Test
    void getById_stockAtOrAboveReorderLevel_notFlagged() {
        Product product = sampleProduct(); // reorderLevel = 10
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(stockMovementRepository.findAllByProductId(1L)).thenReturn(List.of(
                StockMovement.builder().type(MovementType.IN).quantity(20).date(LocalDate.now()).build()
        ));

        ProductResponseDTO response = productService.getById(1L);

        assertThat(response.getCurrentStock()).isEqualTo(20);
        assertThat(response.isBelowReorderLevel()).isFalse();
    }

    @Test
    void getById_unknownProduct_throwsNotFound() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        org.assertj.core.api.Assertions.assertThatThrownBy(() -> productService.getById(99L))
                .isInstanceOf(com.Rajkumar.InventoryManagment.exception.ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }
}