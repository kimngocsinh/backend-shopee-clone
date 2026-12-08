package com.shopee.backend.repository;

import com.shopee.backend.entity.enums.ProductStatus;
import com.shopee.backend.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {
    Optional<Product> findBySlug(String slug);

    Page<Product> findByShopIdAndStatus(Long shopId, ProductStatus status, Pageable pageable);

    int countByShopId(Long shopId);

    @Modifying
    @Query("UPDATE Product p SET p.viewCount = p.viewCount + 1 WHERE p.id = :id")
    void increaseViewCount(@Param("id") Long id);

    @Query("""
           SELECT p FROM Product p
           WHERE p.status = com.shopee.backend.entity.enums.ProductStatus.ACTIVE
                 AND p.category.id = :categoryId AND p.id <> :excludeId
           """)
    Page<Product> findRelated(@Param("categoryId") Long categoryId,
                              @Param("excludeId") Long excludeId,
                              Pageable pageable);

    @Query("""
           SELECT p FROM Product p
           WHERE  p.status = com.shopee.backend.entity.enums.ProductStatus.ACTIVE
           ORDER BY p.sold DESC, p.rating DESC
           """)
    List<Product> findTopSelling(Pageable pageable);


}
