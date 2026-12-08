package com.shopee.backend.repository.spec;

import com.shopee.backend.dto.request.ProductRequests.ProductFilter;
import com.shopee.backend.entity.enums.ProductStatus;
import com.shopee.backend.entity.Product;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Dieu kien loc dong cho trang tim kiem / danh muc.
 */
public class ProductSpecification {
    private ProductSpecification() {
    }

    public static Specification<Product> build(ProductFilter filter, List<Long> categoryIds) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            predicates.add(cb.equal(root.get("status"), ProductStatus.ACTIVE));

            if (filter.getKeyword() != null && !filter.getKeyword().isBlank()) {
                String pattern = "%" + filter.getKeyword().toLowerCase().trim() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("name")), pattern),
                        cb.like(cb.lower(root.get("description")), pattern)

                ));
            }

            if (categoryIds != null && !categoryIds.isEmpty()) {
                predicates.add(root.get("category").get("id").in(categoryIds));
            }

            if (filter.getBrandId() != null) {
                predicates.add(cb.equal(root.get("brand").get("id"), filter.getBrandId()));
            }

            if (filter.getShopId() != null) {
                predicates.add(cb.equal(root.get("shop").get("id"), filter.getShopId()));
            }

            if (filter.getMinPrice() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("price"), filter.getMinPrice()));
            }

            if (filter.getMaxPrice() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("price"), filter.getMaxPrice()));
            }

            if (filter.getMinRating() != null && filter.getMinRating() > 0) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("rating"),
                        BigDecimal.valueOf(filter.getMinRating())));
            }

            if (Boolean.TRUE.equals(filter.getFreeship())) {
                predicates.add(cb.isTrue(root.get("isFreeship")));
            }

            if (filter.getCondition() != null && !filter.getCondition().isBlank()) {
                predicates.add(cb.equal(root.get("condition"), filter.getCondition().toUpperCase()));
            }

            if (filter.getLocation() != null && !filter.getLocation().isBlank()) {
                Join<Object, Object> shopJoin = root.join("shop");
                predicates.add(cb.like(cb.lower(shopJoin.get("address")),
                        "%" + filter.getLocation().toLowerCase() + "%"));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
