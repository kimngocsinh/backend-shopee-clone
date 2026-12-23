package com.shopee.backend.dto.response;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CartResponse {

    @Builder.Default
    private List<ShopGroup> shops = new ArrayList<>();

    private Integer totalItems;
    private Integer selectedItems;
    private BigDecimal selectedSubtotal;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ShopGroup {
        private Long shopId;
        private String shopName;
        private String shopLogo;
        private Boolean isOfficial;
        @Builder.Default
        private List<CartItemResponse> items = new ArrayList<>();
        private BigDecimal subtotal;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CartItemResponse {
        private Long id;
        private Long productId;
        private String productName;
        private String productImage;
        private String productSlug;
        private Long variantId;
        private String variantName;
        private BigDecimal price;
        private BigDecimal originalPrice;
        private Integer quantity;
        private Integer stock;
        private Boolean isSelected;
        private BigDecimal totalPrice;
        /** true khi san pham da bi an/het hang. */
        private Boolean unavailable;
    }
}
