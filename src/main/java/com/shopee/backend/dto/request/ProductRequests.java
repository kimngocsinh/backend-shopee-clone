package com.shopee.backend.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class ProductRequests {

    @Data
    public static class SaveProductRequest {
        @NotBlank(message = "Ten san pham khong duoc de trong")
        @Size(max = 300)
        private String name;

        private String description;

        @NotNull(message = "Vui long chon danh muc")
        private Long categoryId;

        private Long brandId;

        @NotNull(message = "Gia san pham khong duoc de trong")
        @DecimalMin(value = "0", message = "Gia phai lon hon 0")
        private BigDecimal price;

        private BigDecimal originalPrice;

        @NotNull
        @Min(value = 0, message = "So luong khong duoc am")
        private Integer stock;

        private String thumbnailUrl;

        private List<String> imageUrls = new ArrayList<>();

        private String condition;

        private Integer weight;

        private String origin;

        private Boolean isFreeship;

        private String status;

        @Valid
        private List<OptionRequest> options = new ArrayList<>();

        @Valid
        private List<VariantRequest> variants = new ArrayList<>();
    }

    @Data
    public static class OptionRequest {
        @NotBlank
        private String name;

        /** Danh sach gia tri, vd ["Do","Xanh"]. */
        private List<String> values = new ArrayList<>();
    }

    @Data
    public static class VariantRequest {
        private Long id;

        @NotBlank
        private String name;

        private String option1Value;
        private String option2Value;

        @NotNull
        @DecimalMin("0")
        private BigDecimal price;

        private BigDecimal originalPrice;

        @NotNull
        @Min(0)
        private Integer stock;

        private String imageUrl;
    }

    /** Bo loc tim kiem san pham - map tu query param. */
    @Data
    public static class ProductFilter {
        private String keyword;
        private Long categoryId;
        private Long brandId;
        private Long shopId;
        private BigDecimal minPrice;
        private BigDecimal maxPrice;
        private Integer minRating;
        private Boolean freeship;
        private String condition;
        private String location;
        /** newest | popular | price_asc | price_desc | sales | rating */
        private String sortBy = "popular";
    }
}
