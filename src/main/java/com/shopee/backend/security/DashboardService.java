package com.shopee.backend.security;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DashboardService {
//
//    private static final List<OrderStatus> REVENUE_STATUSES =
//            List.of(OrderStatus.DELIVERED, OrderStatus.COMPLETED);
//    private static final DateTimeFormatter DAY_FMT = DateTimeFormatter.ofPattern("dd/MM");
//
//    private final OrderRepository orderRepository;
//    private final ProductRepository productRepository;
//    private final UserRepository userRepository;
//    private final ShopRepository shopRepository;
//
//    @Transactional(readOnly = true)
//    public DashboardResponse.SellerDashboard sellerDashboard(Long shopId) {
//        LocalDateTime startOfToday = LocalDate.now().atStartOfDay();
//        LocalDateTime startOfMonth = LocalDate.now().withDayOfMonth(1).atStartOfDay();
//        LocalDateTime now = LocalDateTime.now();
//
//        var shop = shopRepository.findById(shopId).orElse(null);
//
//        List<DashboardResponse.RevenuePoint> chart = new ArrayList<>();
//        for (int i = 6; i >= 0; i--) {
//            LocalDate day = LocalDate.now().minusDays(i);
//            BigDecimal revenue = orderRepository.sumRevenueByShopBetween(shopId, REVENUE_STATUSES,
//                    day.atStartOfDay(), day.atTime(23, 59, 59));
//            chart.add(DashboardResponse.RevenuePoint.builder()
//                    .label(day.format(DAY_FMT))
//                    .revenue(revenue == null ? BigDecimal.ZERO : revenue)
//                    .orders(0L)
//                    .build());
//        }
//
//        List<DashboardResponse.TopProduct> topProducts = productRepository
//                .findByShopId(shopId, PageRequest.of(0, 5,
//                        org.springframework.data.domain.Sort.by("sold").descending()))
//                .getContent().stream()
//                .map(this::toTopProduct)
//                .toList();
//
//        Long totalSold = productRepository.sumSoldByShop(shopId);
//
//        return DashboardResponse.SellerDashboard.builder()
//                .totalRevenue(orderRepository.sumRevenueByShop(shopId, REVENUE_STATUSES))
//                .revenueToday(orderRepository.sumRevenueByShopBetween(shopId, REVENUE_STATUSES, startOfToday, now))
//                .revenueThisMonth(orderRepository.sumRevenueByShopBetween(shopId, REVENUE_STATUSES, startOfMonth, now))
//                .totalOrders(countAllShopOrders(shopId))
//                .pendingOrders(orderRepository.countByShopIdAndStatus(shopId, OrderStatus.PENDING))
//                .shippingOrders(orderRepository.countByShopIdAndStatus(shopId, OrderStatus.SHIPPING))
//                .completedOrders(orderRepository.countByShopIdAndStatus(shopId, OrderStatus.COMPLETED))
//                .cancelledOrders(orderRepository.countByShopIdAndStatus(shopId, OrderStatus.CANCELLED))
//                .totalProducts(productRepository.countByShopId(shopId))
//                .activeProducts(productRepository.countByShopIdAndStatus(shopId, ProductStatus.ACTIVE))
//                .outOfStockProducts(productRepository.countByShopIdAndStatus(shopId, ProductStatus.OUT_OF_STOCK))
//                .totalSold(totalSold == null ? 0L : totalSold)
//                .followerCount(shop != null ? shop.getFollowerCount() : 0)
//                .shopRating(shop != null ? shop.getRating() : BigDecimal.ZERO)
//                .revenueChart(chart)
//                .topProducts(topProducts)
//                .build();
//    }
//
//    @Transactional(readOnly = true)
//    public DashboardResponse.AdminDashboard adminDashboard() {
//        LocalDateTime startOfToday = LocalDate.now().atStartOfDay();
//
//        Map<String, Long> ordersByStatus = new LinkedHashMap<>();
//        for (OrderStatus status : OrderStatus.values()) {
//            ordersByStatus.put(status.name(), orderRepository.countByStatus(status));
//        }
//
//        List<DashboardResponse.RevenuePoint> chart = new ArrayList<>();
//        for (int i = 6; i >= 0; i--) {
//            LocalDate day = LocalDate.now().minusDays(i);
//            BigDecimal revenue = orderRepository.sumRevenueBetween(REVENUE_STATUSES,
//                    day.atStartOfDay(), day.atTime(23, 59, 59));
//            chart.add(DashboardResponse.RevenuePoint.builder()
//                    .label(day.format(DAY_FMT))
//                    .revenue(revenue == null ? BigDecimal.ZERO : revenue)
//                    .orders(0L)
//                    .build());
//        }
//
//        List<DashboardResponse.TopProduct> topProducts = productRepository
//                .findTopSelling(PageRequest.of(0, 5)).stream()
//                .map(this::toTopProduct)
//                .toList();
//
//        return DashboardResponse.AdminDashboard.builder()
//                .totalUsers(userRepository.count())
//                .totalSellers(userRepository.countByRole(RoleName.ROLE_SELLER))
//                .totalShops(shopRepository.count())
//                .totalProducts(productRepository.count())
//                .totalOrders(orderRepository.count())
//                .totalRevenue(orderRepository.sumRevenue(REVENUE_STATUSES))
//                .newUsersToday(userRepository.countByCreatedAtAfter(startOfToday))
//                .newOrdersToday(orderRepository.countByCreatedAtAfter(startOfToday))
//                .newProductsToday(productRepository.countByCreatedAtAfter(startOfToday))
//                .ordersByStatus(ordersByStatus)
//                .revenueChart(chart)
//                .topProducts(topProducts)
//                .build();
//    }
//
//    private long countAllShopOrders(Long shopId) {
//        long total = 0;
//        for (OrderStatus status : OrderStatus.values()) {
//            total += orderRepository.countByShopIdAndStatus(shopId, status);
//        }
//        return total;
//    }
//
//    private DashboardResponse.TopProduct toTopProduct(Product product) {
//        return DashboardResponse.TopProduct.builder()
//                .id(product.getId())
//                .name(product.getName())
//                .image(product.getThumbnailUrl())
//                .price(product.getPrice())
//                .sold(product.getSold())
//                .rating(product.getRating())
//                .build();
//    }
}
