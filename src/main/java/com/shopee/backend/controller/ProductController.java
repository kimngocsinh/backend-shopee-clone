package com.shopee.backend.controller;

import com.shopee.backend.common.ApiResponse;
import com.shopee.backend.common.PageResponse;
import com.shopee.backend.dto.request.ProductRequests;
import com.shopee.backend.dto.response.ProductResponse;
import com.shopee.backend.security.UserPrincipal;
import com.shopee.backend.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.repository.query.Param;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {
    private final ProductService productService;

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<ProductResponse>>> search(
            @ModelAttribute ProductRequests.ProductFilter filter,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size,
            @AuthenticationPrincipal UserPrincipal principal) {
        //sau này sẽ bổ sung gợi ý tu khoa tim kiem, va gọi y tu dong khi go

        Long userId = principal != null ? principal.getId() : null;
        return ResponseEntity.ok(ApiResponse.success(productService.search(filter, page, size, userId)));
    }

    @GetMapping("/top-selling")
    public ResponseEntity<ApiResponse<List<ProductResponse>>> topSelling(@RequestParam(defaultValue = "12") int limit) {
        return ResponseEntity.ok(ApiResponse.success(productService.getTopSelling(limit)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductResponse>> detail(@PathVariable Long id,
                                                               @AuthenticationPrincipal UserPrincipal principal) {
        Long userId = principal != null ? principal.getId() : null;
        return ResponseEntity.ok(ApiResponse.success(productService.getDetail(id, userId)));
    }

    @GetMapping("/{slug}")
    public ResponseEntity<ApiResponse<ProductResponse>> detailBySlug(@PathVariable String slug,
                                                                     @AuthenticationPrincipal UserPrincipal principal) {
        Long userId = principal != null ? principal.getId() : null;
        return ResponseEntity.ok(ApiResponse.success(productService.getDetailBySlug(slug, userId)));
    }

    @GetMapping("/{id}/related")
    public ResponseEntity<ApiResponse<List<ProductResponse>>> related(@PathVariable Long id,
                                                                      @RequestParam(defaultValue = "12") int limit) {
        return ResponseEntity.ok(ApiResponse.success(productService.getRelated(id, limit)));
    }

    @GetMapping("/shop/{shopId}")
    public ResponseEntity<ApiResponse<PageResponse<ProductResponse>>> byShop(@PathVariable Long shopId,
                                                                             @RequestParam(defaultValue = "popular") String sortBy,
                                                                             @RequestParam(defaultValue = "0") int page,
                                                                             @RequestParam(defaultValue = "12") int size) {
        return ResponseEntity.ok(ApiResponse.success(productService.getByShop(shopId, sortBy, page, size)));
    }

}
