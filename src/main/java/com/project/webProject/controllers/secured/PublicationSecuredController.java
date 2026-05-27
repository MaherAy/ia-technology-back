package com.project.webProject.controllers.secured;

import com.project.webProject.dtos.request.PublicationRequest;
import com.project.webProject.dtos.response.ApiResponse;
import com.project.webProject.entities.Publication;
import com.project.webProject.services.PublicationService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/admin/publications")
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer Authentication")
@PreAuthorize("hasAnyRole('ADMIN', 'USER')")
public class PublicationSecuredController {

    private final PublicationService publicationService;
    @PostMapping
    public ResponseEntity<ApiResponse<Publication>> createPublication(@RequestBody PublicationRequest dto) {
        Publication created = publicationService.create(dto);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(created, "Publication created successfully"));
    }
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Publication>> updatePublication(@PathVariable Long id,@RequestBody PublicationRequest publicationDetails) {
        Publication updatedPublication = publicationService.updatePublication(id, publicationDetails);
        if (updatedPublication != null) {
            return ResponseEntity.ok(ApiResponse.success(updatedPublication, "Publication updated successfully"));
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error("Publication not found with id: " + id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deletePublication(@PathVariable Long id) {
        publicationService.deletePublication(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Publication deleted successfully"));
    }


    @PostMapping("/{id}/upload-pdf")
    public ResponseEntity<ApiResponse<Publication>> uploadPdf(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file) {
        Publication updated = publicationService.uploadPdf(id, file);
        return ResponseEntity.ok(ApiResponse.success(updated, "PDF uploaded successfully"));
    }

    @PostMapping("/{id}/upload-image")
    public ResponseEntity<ApiResponse<Publication>> uploadImage(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file) {
        Publication updated = publicationService.uploadImage(id, file);
        return ResponseEntity.ok(ApiResponse.success(updated, "Image uploaded successfully"));
    }

    @PatchMapping("/{id}/validate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Publication>> validatePublication(@PathVariable Long id) {
        Publication validatedPublication = publicationService.validatePublication(id);
        return ResponseEntity.ok(ApiResponse.success(validatedPublication, "Publication validated and published successfully"));
    }
    @PatchMapping("/{id}/archive")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> archivePublication(@PathVariable Long id) {
        publicationService.archivePublication(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Publication archived successfully"));
    }
}