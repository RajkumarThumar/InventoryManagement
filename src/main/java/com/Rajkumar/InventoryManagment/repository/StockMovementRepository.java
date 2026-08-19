package com.Rajkumar.InventoryManagment.repository;

import com.Rajkumar.InventoryManagment.model.MovementType;
import com.Rajkumar.InventoryManagment.model.StockMovement;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface StockMovementRepository extends JpaRepository<StockMovement, Long> {

    @Query("""
            SELECT m FROM StockMovement m
            WHERE m.product.id = :productId
            AND (:type IS NULL OR m.type = :type)
            """)
    Page<StockMovement> findByProductId(@Param("productId") Long productId,
                                         @Param("type") MovementType type,
                                         Pageable pageable);

    List<StockMovement> findAllByProductId(Long productId);

    boolean existsByProductId(Long productId);
}
