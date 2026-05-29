package com.project.webProject.controllers.secured;

import com.project.webProject.dtos.request.ResearcherRequest;
import com.project.webProject.dtos.response.ApiResponse;
import com.project.webProject.entities.Researcher;
import com.project.webProject.services.ResearcherService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/admin/researchers")
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer Authentication")
@PreAuthorize("hasAnyRole('ADMIN', 'USER','MODERATOR')")
public class ResearcherSecuredController {

    private final ResearcherService researcherService;

    @PostMapping
    public ResponseEntity<ApiResponse<Researcher>> createResearcher(@RequestBody ResearcherRequest dto) {
        Researcher created = researcherService.createResearcher(dto);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(created, "Researcher created successfully"));
    }

    @PutMapping("/modify-display")
    public ResponseEntity<ApiResponse<String>> modifyDisplayResearcher(
            @RequestBody List<Long> researchersIds
    ) {
        researcherService.modifyDisplayResearchers(researchersIds);
        return ResponseEntity.ok(ApiResponse.success("UPDATED SUCCESSFULLY","researchers updated successfully"));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Researcher>> updateResearcher(
            @PathVariable Long id,
            @RequestBody ResearcherRequest dto) {
        Researcher updated = researcherService.updateResearcher(id, dto);
        return ResponseEntity.ok(ApiResponse.success(updated, "Researcher updated successfully"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteResearcher(@PathVariable Long id) {
        researcherService.deleteResearcher(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Researcher deleted successfully"));
    }



    @PostMapping("/{id}/photo")
    public ResponseEntity<ApiResponse<Researcher>> uploadPhoto(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file) {
        Researcher updated = researcherService.uploadPhoto(id, file);
        return ResponseEntity.ok(ApiResponse.success(updated, "Photo uploaded successfully"));
    }
}