package com.shopee.backend.repository;

import com.shopee.backend.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {
    Optional<Category> findBySlug(String id);

    boolean existsBySlug(String slug);

    List<Category> findByParentIsNullAndIsActiveTrueOrderByDisplayOrderAsc();

    List<Category> findByParentIdAndIsActiveTrueOrderByDisplayOrderAsc(Long parentId);

    List<Category> findByIsActiveTrueOrderByDisplayOrderAsc();

    /** Lay id cua chinh no + tat ca danh muc con (2 cap) de loc san pham. */
    @Query("SELECT c.id FROM Category c WHERE c.id = :id OR c.parent.id = :id OR c.parent.parent.id = :id")
    List<Long> findSelfAndDescendantIds(@Param("id") Long id);

}
