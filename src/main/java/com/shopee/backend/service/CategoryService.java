package com.shopee.backend.service;

import com.shopee.backend.config.CacheConfig;
import com.shopee.backend.dto.request.CommonRequests;
import com.shopee.backend.dto.response.CategoryResponse;
import com.shopee.backend.entity.Category;
import com.shopee.backend.exception.BusinessException;
import com.shopee.backend.exception.ResourceNotFoundException;
import com.shopee.backend.mapper.CatalogMapper;
import com.shopee.backend.repository.CategoryRepository;
import com.shopee.backend.util.SlugUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final CatalogMapper catalogMapper;

    @Cacheable(CacheConfig.CATEGORY_TREE)
    @Transactional(readOnly = true)
    public List<CategoryResponse> getTree() {
        return categoryRepository.findByParentIsNullAndIsActiveTrueOrderByDisplayOrderAsc().stream()
                .map(c -> catalogMapper.toResponse(c, true))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> getRootCategories() {
        return categoryRepository.findByParentIsNullAndIsActiveTrueOrderByDisplayOrderAsc().stream()
                .map(c -> catalogMapper.toResponse(c, false))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> getChildren(Long parentId) {
        return categoryRepository.findByParentIdAndIsActiveTrueOrderByDisplayOrderAsc(parentId).stream()
                .map(c -> catalogMapper.toResponse(c, false))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> getAll() {
        return categoryRepository.findAll().stream()
                .map(c -> catalogMapper.toResponse(c, false))
                .toList();
    }

    @Transactional(readOnly = true)
    public CategoryResponse getById(Long id) {
        return catalogMapper.toResponse(findEntity(id), true);
    }

    @Transactional(readOnly = true)
    public CategoryResponse getBySlug(String slug) {
        Category category = categoryRepository.findBySlug(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Khong tim thay danh muc: " + slug));
        return catalogMapper.toResponse(category, true);
    }

    @CacheEvict(value = CacheConfig.CATEGORY_TREE, allEntries = true)
    @Transactional
    public CategoryResponse create(CommonRequests.CategoryRequest request) {
        Category parent = null;
        int level = 1;
        if (request.getParentId() != null) {
            parent = findEntity(request.getParentId());
            level = parent.getLevel() + 1;
        }
        Category category = Category.builder()
                .name(request.getName())
                .slug(uniqueSlug(request.getName()))
                .imageUrl(request.getImageUrl())
                .description(request.getDescription())
                .parent(parent)
                .level(level)
                .displayOrder(request.getDisplayOrder() != null ? request.getDisplayOrder() : 0)
                .isActive(request.getIsActive() == null || request.getIsActive())
                .build();
        return catalogMapper.toResponse(categoryRepository.save(category));
    }

    @CacheEvict(value = CacheConfig.CATEGORY_TREE, allEntries = true)
    @Transactional
    public CategoryResponse update(Long id, CommonRequests.CategoryRequest request) {
        Category category = findEntity(id);
        if (!category.getName().equals(request.getName())) {
            category.setName(request.getName());
            category.setSlug(uniqueSlug(request.getName()));
        }
        category.setImageUrl(request.getImageUrl());
        category.setDescription(request.getDescription());
        if (request.getDisplayOrder() != null) {
            category.setDisplayOrder(request.getDisplayOrder());
        }
        if (request.getIsActive() != null) {
            category.setIsActive(request.getIsActive());
        }
        if (request.getParentId() != null && !request.getParentId().equals(id)) {
            Category parent = findEntity(request.getParentId());
            category.setParent(parent);
            category.setLevel(parent.getLevel() + 1);
        }
        return catalogMapper.toResponse(categoryRepository.save(category));
    }

    @CacheEvict(value = CacheConfig.CATEGORY_TREE, allEntries = true)
    @Transactional
    public void delete(Long id) {
        Category category = findEntity(id);
        if (!category.getChildren().isEmpty()) {
            throw new BusinessException("Khong the xoa danh muc dang co danh muc con");
        }
        categoryRepository.delete(category);
    }

    public Category findEntity(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Danh muc", id));
    }

    private String uniqueSlug(String name) {
        String base = SlugUtil.toSlug(name);
        String slug = base;
        int counter = 1;
        while (categoryRepository.existsBySlug(slug)) {
            slug = base + "-" + counter++;
        }
        return slug;
    }
}
