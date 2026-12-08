package com.shopee.backend.repository;

import com.shopee.backend.entity.FlashSale;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface FlashSaleRepository extends JpaRepository<FlashSale, Long> {
    @Query("""
          SELECT f FROM FlashSale f
           WHERE f.isActive = true AND f.startAt <= :now AND f.endAt >= :now
           ORDER BY f.startAt ASC
           """)
    Optional<FlashSale> findCurrent(@Param("now") LocalDateTime now);

    @Query("SELECT f FROM FlashSale f WHERE f.isActive = true ORDER BY f.startAt ASC")
    List<FlashSale> findAllActive();
}
