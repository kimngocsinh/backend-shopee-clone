package com.shopee.backend.dto.request;

import com.shopee.backend.entity.enums.DiscountType;
import com.shopee.backend.entity.enums.VoucherType;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class CommonRequests {

    /* ---------------- Review ---------------- */
    @Data
    public static class ReviewRequest {
        @NotNull(message = "Thieu san pham can danh gia")
        private Long orderItemId;

        @NotNull
        @Min(value = 1, message = "So sao tu 1 den 5")
        @Max(value = 5, message = "So sao tu 1 den 5")
        private Integer rating;

        @Size(max = 2000)
        private String comment;

        private List<String> imageUrls = new ArrayList<>();

        private Boolean isAnonymous = false;
    }

    @Data
    public static class ReplyReviewRequest {
        @NotBlank(message = "Noi dung phan hoi khong duoc de trong")
        private String reply;
    }

    /* ---------------- Shop ---------------- */
    @Data
    public static class RegisterShopRequest {
        @NotBlank(message = "Ten shop khong duoc de trong")
        @Size(max = 150)
        private String name;

        private String description;

        @NotBlank(message = "Dia chi lay hang khong duoc de trong")
        private String address;

        @NotBlank(message = "So dien thoai khong duoc de trong")
        private String phone;

        private String logoUrl;
        private String coverUrl;
    }

    @Data
    public static class UpdateShopRequest {
        private String name;
        private String description;
        private String address;
        private String phone;
        private String logoUrl;
        private String coverUrl;
    }

    /* ---------------- Category / Brand ---------------- */
    @Data
    public static class CategoryRequest {
        @NotBlank(message = "Ten danh muc khong duoc de trong")
        private String name;
        private String imageUrl;
        private String description;
        private Long parentId;
        private Integer displayOrder;
        private Boolean isActive;
    }

    @Data
    public static class BrandRequest {
        @NotBlank(message = "Ten thuong hieu khong duoc de trong")
        private String name;
        private String logoUrl;
        private Boolean isActive;
    }

    /* ---------------- Banner ---------------- */
    @Data
    public static class BannerRequest {
        private String title;
        @NotBlank(message = "Anh banner khong duoc de trong")
        private String imageUrl;
        private String linkUrl;
        private String position;
        private Integer displayOrder;
        private Boolean isActive;
    }

    /* ---------------- Voucher ---------------- */
    @Data
    public static class VoucherRequest {
        private String code;

        @NotBlank(message = "Ten voucher khong duoc de trong")
        private String name;

        private String description;

        @NotNull
        private VoucherType type;

        @NotNull
        private DiscountType discountType;

        @NotNull
        @Min(value = 0)
        private BigDecimal discountValue;

        private BigDecimal maxDiscount;

        private BigDecimal minOrderAmount;

        @NotNull
        @Min(1)
        private Integer quantity;

        private Integer usageLimitPerUser;

        @NotNull
        private LocalDateTime startAt;

        @NotNull
        private LocalDateTime endAt;

        private Boolean isActive;
    }

    /* ---------------- Flash sale ---------------- */
    @Data
    public static class FlashSaleRequest {
        @NotBlank
        private String name;
        @NotNull
        private LocalDateTime startAt;
        @NotNull
        private LocalDateTime endAt;
        private Boolean isActive;
        private List<FlashSaleItemRequest> items = new ArrayList<>();
    }

    @Data
    public static class FlashSaleItemRequest {
        @NotNull
        private Long productId;
        @NotNull
        private BigDecimal salePrice;
        @NotNull
        @Min(1)
        private Integer quantity;
    }

    /* ---------------- Chat ---------------- */
    @Data
    public static class SendMessageRequest {
        private Long conversationId;
        /** Bat buoc khi tao cuoc tro chuyen moi tu phia nguoi mua. */
        private Long shopId;
        private String content;
        private String imageUrl;
        private Long productId;
    }

    /* ---------------- Admin ---------------- */
    @Data
    public static class UpdateUserStatusRequest {
        @NotBlank
        private String status;
    }

    @Data
    public static class UpdateUserRolesRequest {
        @NotNull
        private List<String> roles;
    }

    /* ---------------- Notification ---------------- */
    @Data
    public static class BroadcastNotificationRequest {
        @NotBlank
        private String title;
        private String content;
        private String type;
        private String imageUrl;
        private String link;
    }
}

