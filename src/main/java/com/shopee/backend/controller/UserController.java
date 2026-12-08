package com.shopee.backend.controller;

import com.shopee.backend.common.ApiResponse;
import com.shopee.backend.dto.request.UpdateAvatarRequest;
import com.shopee.backend.dto.request.UserRequests;
import com.shopee.backend.dto.response.AddressResponse;
import com.shopee.backend.dto.response.UserResponse;
import com.shopee.backend.security.UserPrincipal;
import com.shopee.backend.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /* -----------Ho so -----------*/
    @GetMapping("/profile/{id}")
    public ResponseEntity<ApiResponse<UserResponse>> getProfile(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.success(userService.getProfile(principal.getId())));
    }

    @PutMapping("/profile/{id}")
    public ResponseEntity<ApiResponse<UserResponse>> updateProfile(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody UserRequests.UpdateProfileRequest request) {
        return ResponseEntity.ok(ApiResponse.success(userService.updateProfile(principal.getId(), request)));
    }

    @PutMapping("/avatar/{id}")
    public ResponseEntity<ApiResponse<UserResponse>> updateAvatar(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody UpdateAvatarRequest request
            ) {
        return ResponseEntity.ok(ApiResponse.success(userService.updateAvatar(principal.getId(), request.avatarUrl())));
    }

    /*  ------------------Địa chỉ--------------------*/

    @GetMapping("/addresses")
    public ResponseEntity<ApiResponse<List<AddressResponse>>> listAddresses(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.success(userService.listAddresses(principal.getId())));
    }

    @PostMapping("/address/{id}")
    public ResponseEntity<ApiResponse<AddressResponse>> createAddress (
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestBody UserRequests.AddressRequest request) {
        return ResponseEntity.ok(ApiResponse.created(userService.createAddress(principal.getId(), request),
                "Them dia chi thanh cong"));
    }

    @PutMapping("/{userId}/address/{addressId}")
    public ResponseEntity<ApiResponse<AddressResponse>> updateAddress (
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long addressId,
            @RequestBody UserRequests.AddressRequest request
            ) {
        return ResponseEntity.ok(ApiResponse.success(userService.updateAddress(addressId, principal.getId(), request)));
    }

    @DeleteMapping("/{userId}/address/{addressId}")
    public ResponseEntity<ApiResponse<AddressResponse>> deleteAddress (
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long addressId
    ) {
        userService.deleteAddress(principal.getId(), addressId);
        return ResponseEntity.ok(ApiResponse.success(null, "Da xoa dia chi"));
    }

    @PutMapping("/{userId}/address/default/{addressId}")
    public ResponseEntity<ApiResponse<AddressResponse>> setDefaultAddress(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long addressId
    ) {
        return ResponseEntity.ok(ApiResponse.success(userService.setDefaultAddress(principal.getId(), addressId)));
    }
}
