package com.shopee.backend.mapper;

import com.shopee.backend.dto.response.*;
import com.shopee.backend.entity.Banner;
import com.shopee.backend.entity.Brand;
import com.shopee.backend.entity.Category;
import com.shopee.backend.entity.Product;
import com.shopee.backend.entity.ProductImage;
import com.shopee.backend.entity.Shop;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Component
public class CatalogMapper {

    /* ---------------- Category ---------------- */

    public CategoryResponse toResponse(Category category) {
        return toResponse(category, false);
    }

    public CategoryResponse toResponse(Category category, boolean withChildren) {
        if (category == null) {
            return null;
        }
        CategoryResponse response = CategoryResponse.builder()
                .id(category.getId())
                .name(category.getName())
                .slug(category.getSlug())
                .imageUrl(category.getImageUrl())
                .description(category.getDescription())
                .parentId(category.getParent() != null ? category.getParent().getId() : null)
                .level(category.getLevel())
                .displayOrder(category.getDisplayOrder())
                .isActive(category.getIsActive())
                .build();
        if (withChildren && category.getChildren() != null) {
            response.setChildren(category.getChildren().stream()
                    .filter(c -> Boolean.TRUE.equals(c.getIsActive()))
                    .map(c -> toResponse(c, true))
                    .toList());
        }
        return response;
    }

    /* ---------------- Brand ---------------- */

    public BrandResponse toResponse(Brand brand) {
        if (brand == null) {
            return null;
        }
        return BrandResponse.builder()
                .id(brand.getId())
                .name(brand.getName())
                .slug(brand.getSlug())
                .logoUrl(brand.getLogoUrl())
                .isActive(brand.getIsActive())
                .build();
    }

    /* ---------------- Shop ---------------- */

    public ShopResponse toResponse(Shop shop) {
        if (shop == null) {
            return null;
        }
        return ShopResponse.builder()
                .id(shop.getId())
                .ownerId(shop.getOwner() != null ? shop.getOwner().getId() : null)
                .name(shop.getName())
                .slug(shop.getSlug())
                .logoUrl(shop.getLogoUrl())
                .coverUrl(shop.getCoverUrl())
                .description(shop.getDescription())
                .address(shop.getAddress())
                .phone(shop.getPhone())
                .rating(shop.getRating())
                .ratingCount(shop.getRatingCount())
                .followerCount(shop.getFollowerCount())
                .productCount(shop.getProductCount())
                .responseRate(shop.getResponseRate())
                .isOfficial(shop.getIsOfficial())
                .status(shop.getStatus() != null ? shop.getStatus().name() : null)
                .createdAt(shop.getCreatedAt())
                .build();
    }

    /** Rut gon - dung khi nhung vao card san pham. */
    public ShopResponse toShopSummary(Shop shop) {
        if (shop == null) {
            return null;
        }
        return ShopResponse.builder()
                .id(shop.getId())
                .name(shop.getName())
                .slug(shop.getSlug())
                .logoUrl(shop.getLogoUrl())
                .isOfficial(shop.getIsOfficial())
                .address(shop.getAddress())
                .rating(shop.getRating())
                .build();
    }

    /* ---------------- Product ---------------- */

    /** Bản rút gọn cho danh sách/card. */
    public ProductResponse toCard(Product product) {
        if (product == null) {
            return null;
        }
        return ProductResponse.builder()
                .id(product.getId())
                .name(product.getName())
                .slug(product.getSlug())
                .thumbnailUrl(product.getThumbnailUrl())
                .price(product.getPrice())
                .originalPrice(product.getOriginalPrice())
                .discountPercent(calcDiscount(product.getPrice(), product.getOriginalPrice()))
                .stock(product.getStock())
                .sold(product.getSold())
                .rating(product.getRating())
                .ratingCount(product.getRatingCount())
                .isFreeship(product.getIsFreeship())
                .status(product.getStatus() != null ? product.getStatus().name() : null)
                .categoryId(product.getCategory() != null ? product.getCategory().getId() : null)
                .categoryName(product.getCategory() != null ? product.getCategory().getName() : null)
                .shop(toShopSummary(product.getShop()))
                .createdAt(product.getCreatedAt())
                .build();
    }

    /** Bản đầy đủ cho trang chi tiết. */
    public ProductResponse toDetail(Product product) {
        ProductResponse response = toCard(product);
        if (response == null) {
            return null;
        }
        response.setDescription(product.getDescription());
        response.setViewCount(product.getViewCount());
        response.setFavoriteCount(product.getFavoriteCount());
        response.setCondition(product.getCondition());
        response.setWeight(product.getWeight());
        response.setOriginal(product.getOriginal());
        response.setBrandId(product.getBrand() != null ? product.getBrand().getId() : null);
        response.setBrandName(product.getBrand() != null ? product.getBrand().getName() : null);
        response.setShop(toResponse(product.getShop()));

        List<String> images = product.getImages().stream().map(ProductImage::getImageUrl).toList();
        response.setImages(images.isEmpty() && product.getThumbnailUrl() != null
                ? List.of(product.getThumbnailUrl()) : images);

        response.setOptions(product.getOptions().stream()
                .map(o -> ProductResponse.OptionResponse.builder()
                        .id(o.getId())
                        .name(o.getName())
                        .values(o.valueList())
                        .build())
                .toList());

        response.setVariants(product.getVariants().stream()
                .map(v -> ProductResponse.VariantResponse.builder()
                        .id(v.getId())
                        .name(v.getName())
                        .sku(v.getSku())
                        .option1Value(v.getOption1Value())
                        .option2Value(v.getOption2Value())
                        .price(v.getPrice())
                        .originalPrice(v.getOriginalPrice())
                        .stock(v.getStock())
                        .sold(v.getSold())
                        .imageUrl(v.getImageUrl())
                        .build())
                .toList());

        return response;
    }

    /* ---------------- Banner ---------------- */

    public BannerResponse toResponse(Banner banner) {
        if (banner == null) {
            return null;
        }
        return BannerResponse.builder()
                .id(banner.getId())
                .title(banner.getTitle())
                .imageUrl(banner.getImageUrl())
                .linkUrl(banner.getLinkUrl())
                .position(banner.getPosition())
                .displayOrder(banner.getDisplayOrder())
                .isActive(banner.getIsActive())
                .build();
    }

    public static int calcDiscount(BigDecimal price, BigDecimal originalPrice) {
        if (price == null || originalPrice == null
                || originalPrice.compareTo(BigDecimal.ZERO) <= 0
                || originalPrice.compareTo(price) <= 0) {
            return 0;
        }
        return originalPrice.subtract(price)
                .multiply(BigDecimal.valueOf(100))
                .divide(originalPrice, 0, RoundingMode.HALF_UP)
                .intValue();
    }
}
