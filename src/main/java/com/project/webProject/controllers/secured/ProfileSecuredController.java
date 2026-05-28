package com.project.webProject.controllers.secured;

import com.project.webProject.dtos.request.ChangePasswordRequest;
import com.project.webProject.dtos.request.ProfileUpdateRequest;
import com.project.webProject.dtos.response.ApiResponse;
import com.project.webProject.dtos.response.ProfileResponse;
import com.project.webProject.services.ProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/profile")
@RequiredArgsConstructor
@Tag(name = "Profile")
@Slf4j
@SecurityRequirement(name = "Bearer Authentication")
@PreAuthorize("hasRole('USER')")
public class ProfileSecuredController {

    private final ProfileService profileService;

    @GetMapping("/me")
    @Operation(summary = "Get current user profile")
    public ResponseEntity<ApiResponse<ProfileResponse>> getMyProfile() {
        ProfileResponse profile = profileService.getMyProfile();
        return ResponseEntity.ok(ApiResponse.success(profile, "Profile retrieved successfully"));
    }

    @PutMapping("/me")
    @Operation(summary = "Update current user profile")
    public ResponseEntity<ApiResponse<ProfileResponse>> updateProfile(
            @Valid @RequestBody ProfileUpdateRequest request) {
        ProfileResponse updatedProfile = profileService.updateProfile(request);
        return ResponseEntity.ok(ApiResponse.success(updatedProfile, "Profile updated successfully"));
    }
    @PutMapping("/update-password")
    @Operation(summary = "Update password")
    public ResponseEntity<ApiResponse<String>> updatePassword(
            @Valid @RequestBody ChangePasswordRequest request) {
        String result = profileService.changePassword(request);
        return ResponseEntity.ok(ApiResponse.success(result, "Password updated successfully"));
    }
}