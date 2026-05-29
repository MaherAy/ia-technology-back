package com.project.webProject.controllers.secured;

import com.project.webProject.dtos.response.ApiResponse;
import com.project.webProject.dtos.response.SectionDTO;
import com.project.webProject.services.PublicationService;
import com.project.webProject.services.SectionService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/moderator/sections")
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer Authentication")
@PreAuthorize("hasAnyRole('MODERATOR')")
public class SectionSecuredController {
    private final SectionService sectionService;

    // SectionSecuredController

    @PutMapping
    public ResponseEntity<ApiResponse<List<SectionDTO>>> updateSections(@RequestBody List<SectionDTO> dtos) {
        List<SectionDTO> updated = sectionService.updateSections(dtos);
        return ResponseEntity.ok(ApiResponse.success(updated, "Sections updated successfully"));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<SectionDTO>> createSection(@RequestBody SectionDTO dto) {
        SectionDTO created = sectionService.createSection(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(created, "Section created successfully"));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<SectionDTO>> updateSection(
            @PathVariable Long id,
            @RequestBody SectionDTO dto) {
        SectionDTO updated = sectionService.updateSection(id, dto);
        return ResponseEntity.ok(ApiResponse.success(updated, "Section updated successfully"));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<SectionDTO>>> getAllSections() {
        List<SectionDTO> sections = sectionService.getAllSections();
        return ResponseEntity.ok(ApiResponse.success(sections, "Sections retrieved successfully"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteSection(@PathVariable Long id) {
        sectionService.deleteSection(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Section deleted successfully"));
    }

}
