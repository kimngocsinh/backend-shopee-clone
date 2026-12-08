package com.shopee.backend.service;

import com.shopee.backend.common.PageResponse;
import com.shopee.backend.dto.request.ProductRequests;
import com.shopee.backend.dto.response.ProductResponse;
import com.shopee.backend.entity.*;
import com.shopee.backend.entity.enums.ProductStatus;
import com.shopee.backend.exception.BusinessException;
import com.shopee.backend.exception.ResourceNotFoundException;
import com.shopee.backend.mapper.CatalogMapper;
import com.shopee.backend.repository.*;
import com.shopee.backend.repository.spec.ProductSpecification;
import com.shopee.backend.util.CodeGenerator;
import com.shopee.backend.util.SlugUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final CatalogMapper catalogMapper;
    private final WishlistRepository wishlistRepository;
    private final FlashSaleItemRepository flashSaleItemRepository;
    private final ProductViewRepository productViewRepository;
    private final UserRepository userRepository;
    private final ShopRepository shopRepository;
    private final BrandRepository brandRepository;

    /* ---------------- Tim kiem / danh sach ---------------- */

    @Transactional(readOnly = true)
    public PageResponse<ProductResponse> search(ProductRequests.ProductFilter filter, int page, int size, Long currentUserId) {
        List<Long> categoryIds = null;
        if (filter.getCategoryId() != null) {
            categoryIds = categoryRepository.findSelfAndDescendantIds(filter.getCategoryId());
        }

        Specification<Product> spec = ProductSpecification.build(filter, categoryIds);
        Pageable pageable = PageRequest.of(page, size, resolveSort(filter.getSortBy()));
        Page<Product> result = productRepository.findAll(spec, pageable);
        List<Long> wl = currentUserId != null ? wishlistRepository.findProductIdsByUser(currentUserId) : List.of();
        return PageResponse.of(result, product -> {
            ProductResponse response = catalogMapper.toCard(product);
            response.setIsWishlisted(wl.contains(product.getId()));
            attachFlashSale(response, product.getId());

            return response;
        });
    }

    private Sort resolveSort(String sortBy) {
        if (sortBy == null) {
            return Sort.by(Sort.Direction.DESC, "sold");
        }
        return switch (sortBy) {
            case "newest" -> Sort.by(Sort.Direction.DESC, "createdAt");
            case "price_asc" -> Sort.by(Sort.Direction.ASC, "price");
            case "price_desc" -> Sort.by(Sort.Direction.DESC, "price");
            case "sales" -> Sort.by(Sort.Direction.DESC, "sold");
            case "rating" -> Sort.by(Sort.Direction.DESC, "rating");
            default -> Sort.by(Sort.Direction.DESC, "sold").and(Sort.by(Sort.Direction.DESC, "viewCount"));
        };
    }

    @Transactional
    public ProductResponse getDetail(Long id, Long currentUserId) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("San pham", id));
        productRepository.increaseViewCount(id);
        ProductResponse response = catalogMapper.toDetail(product);
        response.setIsWishlisted(wishlistRepository.existsByUserIdAndProductId(currentUserId, id));
        attachFlashSale(response, product.getId());
        return response;
    }

    @Transactional
    public ProductResponse getDetailBySlug(String slug, Long currentUserId) {
        Product product = productRepository.findBySlug(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Khong tim thay san pham: " + slug));

        return getDetail(product.getId(),  currentUserId);
    }

    @Transactional
    public PageResponse<ProductResponse> getByShop(Long shopId, String sortBy, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, resolveSort(sortBy));
        return PageResponse.of(
                productRepository.findByShopIdAndStatus(shopId, ProductStatus.ACTIVE, pageable),
                catalogMapper::toCard);
    }

    /**
     * Lấy ra các sản phẩm bán chạy
     * @param limit
     * @return
     */
    @Transactional(readOnly = true)
    public List<ProductResponse> getTopSelling(int limit) {
        return productRepository.findTopSelling(PageRequest.of(0, limit))
                .stream()
                .map(catalogMapper::toCard)
                .toList();
    }

    /**
     * Lấy sản phẩm liên quan
     * @param productId
     * @param limit
     * @return
     */
    @Transactional(readOnly = true)
    public List<ProductResponse> getRelated(Long productId, int limit) {
        Product product = findEntity(productId);
        if (product.getCategory() == null) {
            return List.of();
        }
        return productRepository.findRelated(product.getCategory().getId(), productId,
                PageRequest.of(0, limit, Sort.by(Sort.Direction.DESC, "sold")))
                .getContent().stream()
                .map(catalogMapper::toCard)
                .toList();
    }

    /**
     * Xem sản phẩm gần đây
     * @param userId
     * @param limit
     * @return
     */
    public List<ProductResponse> getRecentlyViewed(Long userId, int limit) {
        return productViewRepository.findRecentProducts(userId, PageRequest.of(0, limit))
                .stream()
                .map(catalogMapper::toCard)
                .toList();
    }


    /* ---------------- San pham da xem ---------------- */
    private void recordView(Long userId, Product product) {
        productViewRepository.findByUserIdAndProductId(userId, product.getId())
                .ifPresentOrElse(view -> {
                    view.setViewedAt(LocalDateTime.now());
                    productViewRepository.save(view);
                }, () -> {
                    userRepository.findById(userId).ifPresent(user ->
                        productViewRepository.save(ProductView.builder()
                                .user(user).product(product).viewedAt(LocalDateTime.now()).build()));
                });
    }

    /* ---------------- CRUD phia nguoi ban ---------------- */
    public ProductResponse create(Long shopId, ProductRequests.SaveProductRequest request) {
        Shop shop = shopRepository.findById(shopId)
                .orElseThrow(() -> new ResourceNotFoundException("Shop", shopId));
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Danh muc", request.getCategoryId()));
        Brand brand = request.getBrandId() != null
                ? brandRepository.findById(request.getBrandId()).orElse(null):null;

        Product product = Product.builder()
                .shop(shop)
                .category(category)
                .brand(brand)
                .name(request.getName())
                .slug(uniqueSlug(request.getName()))
                .description(request.getDescription())
                .thumbnailUrl(resolveThumbnail(request))
                .price(request.getPrice())
                .originalPrice(request.getOriginalPrice() != null ? request.getOriginalPrice() : request.getPrice())
                .stock(request.getStock())
                .condition(request.getCondition() != null ? request.getCondition() : "NEW")
                .weight(request.getWeight() != null ? request.getWeight() : 500)
                .original(request.getOrigin())
                .isFreeship(Boolean.TRUE.equals(request.getIsFreeship()))
                .status(request.getStatus() != null
                        ? ProductStatus.valueOf(request.getStatus()) : ProductStatus.ACTIVE)
                .build();

        applyImages(product, request);
        applyOptionsAndVariants(product, request);
        syncPriceAndStockFromVariants(product);

        product = productRepository.save(product);
        shop.setProductCount(productRepository.countByShopId(shopId));
        shopRepository.save(shop);
        return catalogMapper.toDetail(product);
    }

    @Transactional
    public ProductResponse update(Long shopId, Long productId, ProductRequests.SaveProductRequest request) {
        Product product = findEntity(productId);
        assertOwnedByShop(product, shopId);
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Danh muc", request.getCategoryId()));
        if (!product.getName().equals(request.getName())) {
            product.setName(request.getName());
            product.setSlug(uniqueSlug(request.getName()));
        }
        product.setCategory(category);
        product.setBrand(request.getBrandId() != null
                ? brandRepository.findById(request.getBrandId()).orElse(null) : null);
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setOriginalPrice(request.getOriginalPrice() != null
                ? request.getOriginalPrice() : request.getPrice());
        product.setStock(request.getStock());
        product.setThumbnailUrl(resolveThumbnail(request));
        if (request.getCondition() != null) {
            product.setCondition(request.getCondition());
        }
        if (request.getWeight() != null) {
            product.setWeight(request.getWeight());
        }
        product.setOriginal(request.getOrigin());
        product.setIsFreeship(Boolean.TRUE.equals(request.getIsFreeship()));
        if (request.getStatus() != null) {
            product.setStatus(ProductStatus.valueOf(request.getStatus()));
        }
        product.getImages().clear();
        applyImages(product, request);
        product.getOptions().clear();
        product.getVariants().clear();

        applyOptionsAndVariants(product, request);
        syncPriceAndStockFromVariants(product);
        return catalogMapper.toDetail(productRepository.save(product));
    }

    @Transactional
    public void updateStatus(Long shopId, Long productId, String status) {
        Product product = findEntity(productId);
        assertOwnedByShop(product, shopId);
        product.setStatus(ProductStatus.valueOf(status.toUpperCase()));
        productRepository.save(product);
    }

    @Transactional
    public void delete(Long shopId, Long productId) {
        Product product = findEntity(productId);
        assertOwnedByShop(product, shopId);
        product.setStatus(ProductStatus.HIDDEN);
        productRepository.save(product);
    }

    /* ---------------- Admin ---------------- */
    @Transactional
    public void adminUpdateStatus(Long productId, String status){
        Product product = findEntity(productId);
        product.setStatus(ProductStatus.valueOf(status.toUpperCase()));
        productRepository.save(product);
    }

    @Transactional
    public void delete(Long productId) {
        productRepository.delete(findEntity(productId));
    }

    private void attachFlashSale(ProductResponse response, Long productId) {
        Optional<FlashSaleItem> item = flashSaleItemRepository.findActiveByProduct(productId, LocalDateTime.now());
        item.ifPresent(fs -> response.setFlashSale(ProductResponse.FlashSaleInfo.builder()
                .flashSaleId(fs.getFlashSale().getId())
                .salePrice(fs.getSalePrice())
                .quantity(fs.getQuantity())
                .sold(fs.getSold())
                .endAt(fs.getFlashSale().getEndAt())
                .build()));
    }

    private String resolveThumbnail(ProductRequests.SaveProductRequest request) {
        if (request.getThumbnailUrl() != null && !request.getThumbnailUrl().isBlank()) {
            return request.getThumbnailUrl();
        }
        return request.getImageUrls().isEmpty() ? null : request.getImageUrls().getFirst();
    }

    private String uniqueSlug(String name) {
        String base = SlugUtil.toSlug(name);
        String slug = base + "-" + CodeGenerator.random(5).toLowerCase();
        return slug.length() > 340 ? slug.substring(0, 340) : slug;
    }

    private void applyImages(Product product, ProductRequests.SaveProductRequest request) {
        int position = 0;
        for (String url : request.getImageUrls()) {
            if (url == null || url.isBlank()) {
                continue;
            }
            product.addImage(ProductImage.builder().imageUrl(url).position(position++).build());
        }
    }

    private void applyOptionsAndVariants(Product product, ProductRequests.SaveProductRequest request) {
        int position = 0;
        for (ProductRequests.OptionRequest option : request.getOptions()) {
            if (option.getValues() == null || option.getValues().isEmpty()) {
                continue;
            }
            product.addOption(ProductOption.builder()
                    .name(option.getName())
                    .values(String.join("|", option.getValues()))
                    .position(position++)
                    .build());
        }
        for (ProductRequests.VariantRequest variant : request.getVariants()) {
            product.addVariant(ProductVariant.builder()
                    .name(variant.getName())
                    .sku(CodeGenerator.sku())
                    .option1Value(variant.getOption1Value())
                    .option2Value(variant.getOption2Value())
                    .price(variant.getPrice())
                    .originalPrice(variant.getOriginalPrice() != null
                            ? variant.getOriginalPrice() : variant.getPrice())
                    .stock(variant.getStock())
                    .imageUrl(variant.getImageUrl())
                    .build());
        }
    }

    /** Gia hien thi = gia thap nhat cua cac phan loai, ton kho = tong ton kho. */
    private void syncPriceAndStockFromVariants(Product product) {
        if (product.getVariants().isEmpty()) {
            return;
        }
        BigDecimal minPrice = product.getVariants().stream()
                .map(ProductVariant::getPrice)
                .min(Comparator.naturalOrder())
                .orElse(product.getPrice());
        BigDecimal maxOriginal = product.getVariants().stream()
                .map(v -> v.getOriginalPrice() != null ? v.getOriginalPrice() : v.getPrice())
                .max(Comparator.naturalOrder())
                .orElse(product.getOriginalPrice());
        int totalStock = product.getVariants().stream().mapToInt(ProductVariant::getStock).sum();

        product.setPrice(minPrice);
        product.setOriginalPrice(maxOriginal);
        product.setStock(totalStock);
    }

    /* ---------------- Helper ---------------- */
    public Product findEntity(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("San pham", id));
    }

    private void assertOwnedByShop(Product product, Long shopId) {
        if(!product.getShop().getId().equals(shopId)) {
            throw new BusinessException("San pham nay khong thuoc shop cua ban");
        }
    }

}
