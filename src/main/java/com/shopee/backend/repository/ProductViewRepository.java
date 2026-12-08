package com.shopee.backend.repository;

import com.shopee.backend.entity.Product;
import com.shopee.backend.entity.ProductView;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductViewRepository extends JpaRepository<ProductView, Long> {

    Optional<ProductView> findByUserIdAndProductId(Long userId, Long productId);

    @Query("""
           SELECT pv.product FROM ProductView pv
           WHERE pv.product.status = com.shopee.backend.entity.enums.ProductStatus.ACTIVE
                 AND pv.user.id = :userId
           ORDER BY pv.viewedAt DESC
           """)
    List<Product> findRecentProducts(@Param("userId") Long userId, Pageable pageable);

}
