package com.shopee.backend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShopResponse {

    private Long id;
    private Long ownerId;
    private String name;
    private String slug;
    private String logoUrl;
    private String coverUrl;
    private String description;
    private String address;
    private String phone;
    private BigDecimal rating;
    private Integer ratingCount;
    private Integer followerCount;
    private Integer productCount;
    private Integer responseRate;
    private Boolean isOfficial;
    private String status;
    private Boolean isFollowing;
    private LocalDateTime createdAt;
}
