package com.shopee.backend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class DashboardResponse {

    /** Thong ke cho Kenh Nguoi Ban. */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SellerDashboard {
        private BigDecimal totalRevenue;
        private BigDecimal revenueToday;
        private BigDecimal revenueThisMonth;
        private Long totalOrders;
        private Long pendingOrders;
        private Long shippingOrders;
        private Long completedOrders;
        private Long cancelledOrders;
        private Long totalProducts;
        private Long activeProducts;
        private Long outOfStockProducts;
        private Long totalSold;
        private Integer followerCount;
        private BigDecimal shopRating;
        @Builder.Default
        private List<RevenuePoint> revenueChart = new ArrayList<>();
        @Builder.Default
        private List<TopProduct> topProducts = new ArrayList<>();
    }

    /** Thong ke cho Admin. */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AdminDashboard {
        private Long totalUsers;
        private Long totalSellers;
        private Long totalShops;
        private Long totalProducts;
        private Long totalOrders;
        private BigDecimal totalRevenue;
        private Long newUsersToday;
        private Long newOrdersToday;
        private Long newProductsToday;
        private Map<String, Long> ordersByStatus;
        @Builder.Default
        private List<RevenuePoint> revenueChart = new ArrayList<>();
        @Builder.Default
        private List<TopProduct> topProducts = new ArrayList<>();
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RevenuePoint {
        private String label;
        private BigDecimal revenue;
        private Long orders;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TopProduct {
        private Long id;
        private String name;
        private String image;
        private BigDecimal price;
        private Integer sold;
        private BigDecimal rating;
    }
}