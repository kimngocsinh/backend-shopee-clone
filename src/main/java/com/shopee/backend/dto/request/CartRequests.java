package com.shopee.backend.dto.request;

import java.util.List;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

public class CartRequests {
    @Data
    public static class AddToCartRequest {
        @NotNull(message = "Thieu id san pham")
        private Long productId;

        private Long variantId;

        @NotNull
        @Min(value = 1, message = "So luong toi thieu la 1")
        private Integer quantity = 1;
    }

    @Data
    public static class UpdateCartItemRequest {
        @Min(value = 1, message = "So luong toi thieu la 1")
        private Integer quantity;

        private Long variantId;

        private Boolean isSelected;
    }

    @Data
    public static class SelectItemsRequest {
        private List<Long> itemIds;
        private Boolean selected = true;
        /** Neu true thi ap dung cho toan bo gio hang. */
        private Boolean all = false;
    }

    @Data
    public static class DeleteItemsRequest {
        @NotNull
        private List<Long> itemIds;
    }
}
