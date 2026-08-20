// Stretch goal: Unit tests for core business logic.
package com.Rajkumar.InventoryManagment.service;

import com.Rajkumar.InventoryManagment.dto.StockMovementRequestDTO;
import com.Rajkumar.InventoryManagment.dto.StockMovementResponseDTO;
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
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StockMovementServiceTest {

    @Mock
    private StockMovementRepository stockMovementRepository;
    @Mock
    private ProductRepository productRepository;
    @Mock
    private ProductService productService;

    @InjectMocks
    private StockMovementService stockMovementService;

    private Product sampleProduct() {
        return Product.builder().id(1L).name("Widget").sku("WID-001")
                .category("Hardware").reorderLevel(10).build();
    }

    @Test
    void create_outMovement_exceedingStock_throws() {
        Product product = sampleProduct();
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(productService.computeStock(1L)).thenReturn(5);

        StockMovementRequestDTO request = new StockMovementRequestDTO(
                MovementType.OUT, 20, LocalDate.now(), 1L);

        assertThatThrownBy(() -> stockMovementService.create(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("only 5");
    }

    @Test
    void create_outMovement_withinStock_succeeds() {
        Product product = sampleProduct();
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(productService.computeStock(1L)).thenReturn(50);
        when(stockMovementRepository.save(any(StockMovement.class))).thenAnswer(inv -> {
            StockMovement m = inv.getArgument(0);
            m.setId(99L);
            return m;
        });

        StockMovementRequestDTO request = new StockMovementRequestDTO(
                MovementType.OUT, 20, LocalDate.now(), 1L);

        StockMovementResponseDTO response = stockMovementService.create(request);

        assertThat(response.getId()).isEqualTo(99L);
        assertThat(response.getQuantity()).isEqualTo(20);
    }

    @Test
    void create_inMovement_neverBlockedByStockCheck() {
        Product product = sampleProduct();
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(stockMovementRepository.save(any(StockMovement.class))).thenAnswer(inv -> {
            StockMovement m = inv.getArgument(0);
            m.setId(1L);
            return m;
        });

        StockMovementRequestDTO request = new StockMovementRequestDTO(
                MovementType.IN, 1000, LocalDate.now(), 1L);

        StockMovementResponseDTO response = stockMovementService.create(request);

        assertThat(response.getType()).isEqualTo(MovementType.IN);
    }

    @Test
    void create_unknownProduct_throwsNotFound() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        StockMovementRequestDTO request = new StockMovementRequestDTO(
                MovementType.IN, 10, LocalDate.now(), 99L);

        assertThatThrownBy(() -> stockMovementService.create(request))
                .hasMessageContaining("not found");
    }

    @Test
    void update_outMovement_excludesItsOwnCurrentContributionBeforeChecking() {
        // Movement already contributes -10 (an existing OUT of 10) to the current stock of 30.
        // Editing it to remove 25 should be allowed: 30 - (-10 contribution removed) = 40 available.
        Product product = sampleProduct();
        StockMovement existing = StockMovement.builder()
                .id(5L).type(MovementType.OUT).quantity(10).date(LocalDate.now()).product(product).build();

        when(stockMovementRepository.findById(5L)).thenReturn(Optional.of(existing));
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(productService.computeStock(1L)).thenReturn(30);
        when(stockMovementRepository.save(any(StockMovement.class))).thenAnswer(inv -> inv.getArgument(0));

        StockMovementRequestDTO request = new StockMovementRequestDTO(
                MovementType.OUT, 25, LocalDate.now(), 1L);

        StockMovementResponseDTO response = stockMovementService.update(5L, request);

        assertThat(response.getQuantity()).isEqualTo(25);
    }
}