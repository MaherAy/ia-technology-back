package com.project.webProject.controllers.secured;

import com.project.webProject.dtos.request.AnnouncementRequest;
import com.project.webProject.dtos.response.ApiResponse;
import com.project.webProject.entities.Announcement;
import com.project.webProject.security.UserPrincipal;
import com.project.webProject.services.AnnouncementService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/moderator/announcements")
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer Authentication")
@PreAuthorize("hasAnyRole('ADMIN', 'MODERATOR')")
public class AnnouncementSecuredController {

    private final AnnouncementService announcementService;

    @PostMapping
    public ResponseEntity<ApiResponse<Announcement>> create(
            @RequestBody AnnouncementRequest dto,
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        Long moderatorId = userPrincipal.getId();
        Announcement created = announcementService.create(dto, moderatorId);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(created, "Announcement created successfully"));
    }

    @PutMapping("/modify-display")
    public ResponseEntity<ApiResponse<String>> modifyDisplayAnnouncements(
            @RequestBody List<Long> annoucementsIds
    ) {
        announcementService.modifyDisplayAnnoucements(annoucementsIds);
        return ResponseEntity.ok(ApiResponse.success("UPDATED SUCCESSFULLY","announcements updated successfully"));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Announcement>> update(
            @PathVariable Long id,
            @RequestBody AnnouncementRequest dto) {
        return ResponseEntity.ok(ApiResponse.success(
                announcementService.update(id, dto), "Announcement updated successfully"));
    }

    @PatchMapping("/{id}/pin")
    public ResponseEntity<ApiResponse<Announcement>> togglePin(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(
                announcementService.togglePin(id), "Pin status toggled successfully"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        announcementService.delete(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Announcement deleted successfully"));
    }

    @PatchMapping("/{id}/unpin")
    public ResponseEntity<ApiResponse<Announcement>> unpin(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(
                announcementService.unpin(id), "Announcement unpinned successfully"));
    }
}