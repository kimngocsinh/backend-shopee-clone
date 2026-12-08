package com.shopee.backend.repository;

import com.shopee.backend.entity.FlashSaleItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface FlashSaleItemRepository extends JpaRepository<FlashSaleItem, Long> {
    List<FlashSaleItem> findByFlashSaleId(Long flashSaleId);

    @Query("""
            SELECT i FROM FlashSaleItem i
            WHERE i.product.id = :productId AND i.flashSale.isActive = true
                  AND i.flashSale.startAt <= :now AND i.flashSale.endAt >= :now
            """)
    Optional<FlashSaleItem> findActiveByProduct(@Param("productId") Long productId, @Param("now") LocalDateTime now);
}
