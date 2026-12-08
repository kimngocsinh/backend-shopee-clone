package com.shopee.backend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CategoryResponse {

    private Long id;
    private String name;
    private String slug;
    private String imageUrl;
    private String description;
    private Long parentId;
    private Integer level;
    private Integer displayOrder;
    private Boolean isActive;
    private Long productCount;

    @Builder.Default
    private List<CategoryResponse> children = new ArrayList<>();
}
