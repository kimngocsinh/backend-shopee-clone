package com.shopee.backend.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.shopee.backend.dto.request.CartRequests.AddToCartRequest;
import com.shopee.backend.dto.request.CartRequests.UpdateCartItemRequest;
import com.shopee.backend.dto.response.CartResponse;
import com.shopee.backend.dto.response.CartResponse.ShopGroup;
import com.shopee.backend.entity.Cart;
import com.shopee.backend.entity.CartItem;
import com.shopee.backend.entity.Product;
import com.shopee.backend.entity.ProductVariant;
import com.shopee.backend.entity.Shop;
import com.shopee.backend.entity.enums.ProductStatus;
import com.shopee.backend.exception.BusinessException;
import com.shopee.backend.exception.ResourceNotFoundException;
import com.shopee.backend.repository.CartItemRepository;
import com.shopee.backend.repository.CartRepository;
import com.shopee.backend.repository.ProductRepository;
import com.shopee.backend.repository.ProductVariantRepository;
import com.shopee.backend.repository.UserRepository;

import lombok.RequiredArgsConstructor;
import lombok.var;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartRepository cartRepository;
    private final UserRepository userRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final ProductVariantRepository productVariantRepository;

    @Transactional
    public CartResponse getCart(Long userId) {
        Cart cart = getOrCreateCart(userId);
        List<CartItem> items = cartItemRepository.findByCartId(cart.getId());
        return buildResponse(items);
    }

    /**
     * Them san pham vao gio hang
     * 
     * @param userId
     * @param request
     * @return
     */
    @Transactional
    public CartResponse addToCart(Long userId, AddToCartRequest request) {
        // tim gio hang chua co thi tao moi
        Cart cart = getOrCreateCart(userId);
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("SanPham", request.getProductId()));

        // kiem tra san pham ton tai va hoat dong
        if (product.getStatus() != ProductStatus.ACTIVE) {
            throw new BusinessException("san pham hien khong con ban");
        }
        ProductVariant variant = null;
        if (request.getVariantId() != null) {
            variant = productVariantRepository.findById(request.getVariantId())
                    .orElseThrow(() -> new ResourceNotFoundException("phien ban san pham", request.getVariantId()));
            if (!variant.getProduct().getId().equals(product.getId())) {
                throw new BusinessException("Phan loai nay khong thuoc san pham nay");
            }
        } else if (!product.getVariants().isEmpty()) {
            throw new BusinessException("Vui long chon phan loai hang");
        }

        int availableStock = variant != null ? variant.getStock() : product.getStock();

        CartItem item = (variant != null
                ? cartItemRepository.findByCartIdAndProductIdAndVariantId(cart.getId(), product.getId(),
                        variant.getId())
                : cartItemRepository.findByCartIdAndProductIdAndVariantIsNull(cart.getId(), product.getId()))
                .orElse(null);

        int newQuantity = request.getQuantity() + (item != null ? item.getQuantity() : 0);
        if (newQuantity > availableStock) {
            throw new BusinessException("So luong vươt qua ton kho (con " + availableStock + " san pham)");
        }

        if (item == null) {
            item = CartItem.builder()
                    .cart(cart)
                    .product(product)
                    .variant(variant)
                    .quantity(request.getQuantity())
                    .isSelected(true)
                    .build();
        } else {
            item.setQuantity(newQuantity);
        }
        cartItemRepository.save(item);

        return buildResponse(cartItemRepository.findByCartId(cart.getId()));
    }

    /**
     * update san pham
     * 
     * @param userId
     * @param itemId
     * @param request
     * @return
     */
    @Transactional
    public CartResponse updateItem(Long userId, Long itemId, UpdateCartItemRequest request) {
        Cart cart = getOrCreateCart(userId);
        CartItem item = cartItemRepository.findByIdAndCartId(itemId, cart.getId())
                .orElseThrow(() -> new ResourceNotFoundException("San pham trong gio hang", itemId));

        if (request.getVariantId() != null) {
            ProductVariant variant = productVariantRepository.findById(request.getVariantId())
                    .orElseThrow(() -> new ResourceNotFoundException("Phan loai san pham", request.getVariantId()));
            if (!variant.getProduct().getId().equals(item.getProduct().getId())) {
                throw new BusinessException("Phan loai khong thuoc san pham nay");
            }
            item.setVariant(variant);
        }

        if (request.getQuantity() != null) {
            int stock = item.getVariant() != null ? item.getVariant().getStock() : item.getProduct().getStock();
            if (request.getQuantity() > stock) {
                throw new BusinessException("So luong vuot qua ton kho (con + " + stock + " san pham");
            }
            item.setQuantity(request.getQuantity());
        }

        if (request.getIsSelected() != null) {
            item.setIsSelected(request.getIsSelected());
        }

        cartItemRepository.save(item);

        return buildResponse(cartItemRepository.findByCartId(cart.getId()));
    }

    /* ------------------Helper------------------- */
    public Cart getOrCreateCart(Long userId) {
        return cartRepository.findByUserId(userId).orElseGet(() -> {
            var user = userRepository.findById(userId).orElseThrow(
                    () -> new ResourceNotFoundException("Nguoi dung", userId));
            return cartRepository.save(Cart.builder().user(user).build());
        });
    }

    private CartResponse buildResponse(List<CartItem> items) {
        Map<Long, ShopGroup> groups = new LinkedHashMap<>();
        int selectedCount = 0;
        BigDecimal selectedSubtotal = BigDecimal.ZERO;

        for (CartItem item : items) {
            Product product = item.getProduct();
            Shop shop = product.getShop();

            ShopGroup group = groups.computeIfAbsent(shop.getId(), id -> {
                return ShopGroup.builder()
                        .shopId(shop.getId())
                        .shopName(shop.getName())
                        .shopLogo(shop.getLogoUrl())
                        .isOfficial(shop.getIsOfficial())
                        .items(new ArrayList<>())
                        .subtotal(BigDecimal.ZERO)
                        .build();
            });

            BigDecimal price = item.getVariant() != null ? item.getVariant().getPrice() : product.getPrice();
            BigDecimal originalPrice = item.getVariant() != null ? item.getVariant().getOriginalPrice()
                    : product.getOriginalPrice();
            int stock = item.getVariant() != null ? item.getVariant().getStock() : product.getStock();
            BigDecimal lineTotal = price.multiply(BigDecimal.valueOf(item.getQuantity()));
            boolean unavailable = product.getStatus() != ProductStatus.ACTIVE || stock <= 0;

            group.getItems().add(CartResponse.CartItemResponse.builder()
                    .id(item.getId())
                    .productId(product.getId())
                    .productName(product.getName())
                    .productImage(product.getThumbnailUrl())
                    .productSlug(product.getSlug())
                    .variantId(item.getVariant() != null ? item.getVariant().getId() : null)
                    .variantName(item.getVariant() != null ? item.getVariant().getName() : null)
                    .price(price)
                    .originalPrice(originalPrice)
                    .quantity(item.getQuantity())
                    .stock(stock)
                    .isSelected(item.getIsSelected())
                    .totalPrice(lineTotal)
                    .unavailable(unavailable)
                    .build());

            group.setSubtotal(group.getSubtotal().add(lineTotal));

            if (Boolean.TRUE.equals(item.getIsSelected()) && !unavailable) {
                selectedCount++;
                selectedSubtotal = selectedSubtotal.add(lineTotal);
            }
        }
        return CartResponse.builder()
                .shops(new ArrayList<>(groups.values()))
                .totalItems(items.size())
                .selectedItems(selectedCount)
                .selectedSubtotal(selectedSubtotal)
                .build();
    }
}
