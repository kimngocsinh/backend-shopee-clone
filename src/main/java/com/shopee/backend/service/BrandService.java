package com.shopee.backend.service;

import com.shopee.backend.dto.request.CommonRequests;
import com.shopee.backend.dto.response.BrandResponse;
import com.shopee.backend.entity.Brand;
import com.shopee.backend.exception.ResourceNotFoundException;
import com.shopee.backend.mapper.CatalogMapper;
import com.shopee.backend.repository.BrandRepository;
import com.shopee.backend.util.SlugUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BrandService {

    private final BrandRepository brandRepository;
    private final CatalogMapper catalogMapper;

    @Transactional(readOnly = true)
    public List<BrandResponse> getAll() {
        return brandRepository.findByIsActiveTrueOrderByNameAsc().stream()
                .map(catalogMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public BrandResponse getById(Long brandId) {
        return catalogMapper.toResponse(findEntity(brandId));
    }

    @Transactional
    public BrandResponse create(CommonRequests.BrandRequest request) {
        Brand brand = Brand.builder()
                .name(request.getName())
                .slug(uniqueSlug(request.getName()))
                .logoUrl(request.getLogoUrl())
                .isActive(request.getIsActive() == null || request.getIsActive())
                .build();
        return catalogMapper.toResponse(brandRepository.save(brand));
    }

    @Transactional
    public BrandResponse update(Long id, CommonRequests.BrandRequest request) {
        Brand brand = findEntity(id);
        if (!brand.getName().equals(request.getName())) {
            brand.setSlug(uniqueSlug(request.getName()));
        }
        brand.setLogoUrl(request.getLogoUrl());
        if (request.getIsActive() != null) {
            brand.setIsActive(request.getIsActive());
        }
        return catalogMapper.toResponse(brandRepository.save(brand));
    }

    @Transactional
    public void delete(Long id) {
        brandRepository.delete(findEntity(id));
    }

    public Brand findEntity(Long id) {
        return brandRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Thuong hieu", id));
    }

    private String uniqueSlug(String name) {
        String base = SlugUtil.toSlug(name);
        String slug = base;
        int counter = 1;
        while (brandRepository.existsBySlug(slug)) {
            slug = base + "-" + counter++;
        }
        return slug;
    }

}
