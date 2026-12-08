package com.shopee.backend.dto.response;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Dung cho ca danh sach (card) lan chi tiet san pham. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductResponse {

    private Long id;
    private String name;
    private String slug;
    private String description;
    private String thumbnailUrl;
    private BigDecimal price;
    private BigDecimal originalPrice;
    private Integer discountPercent;
    private Integer stock;
    private Integer sold;
    private BigDecimal rating;
    private Integer ratingCount;
    private Integer viewCount;
    private Integer favoriteCount;
    private String condition;
    private Integer weight;
    private String original;
    private Boolean isFreeship;
    private String status;
    private LocalDateTime createdAt;

    private Long categoryId;
    private String categoryName;
    private Long brandId;
    private String brandName;

    private ShopResponse shop;

    @Builder.Default
    private List<String> images = new ArrayList<>();

    @Builder.Default
    private List<OptionResponse> options = new ArrayList<>();

    @Builder.Default
    private List<VariantResponse> variants = new ArrayList<>();

    /** Thong tin flash sale dang chay (neu co). */
    private FlashSaleInfo flashSale;

    private Boolean isWishlisted;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OptionResponse {
        private Long id;
        private String name;
        private List<String> values;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class VariantResponse {
        private Long id;
        private String name;
        private String sku;
        private String option1Value;
        private String option2Value;
        private BigDecimal price;
        private BigDecimal originalPrice;
        private Integer stock;
        private Integer sold;
        private String imageUrl;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FlashSaleInfo {
        private Long flashSaleId;
        private BigDecimal salePrice;
        private Integer quantity;
        private Integer sold;
        private LocalDateTime endAt;
    }
}
