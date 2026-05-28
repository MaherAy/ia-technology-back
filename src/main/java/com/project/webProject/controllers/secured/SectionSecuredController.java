package com.project.webProject.controllers.secured;

import com.project.webProject.dtos.response.SectionDTO;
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

    // Endpoint modérateur → mise à jour
    @PutMapping
    public ResponseEntity<List<SectionDTO>> updateSections(@RequestBody List<SectionDTO> dtos) {
        return ResponseEntity.ok(sectionService.updateSections(dtos));
    }
    // Créer une section
    @PostMapping
    public ResponseEntity<SectionDTO> createSection(@RequestBody SectionDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(sectionService.createSection(dto));
    }

    // Modifier une section par ID
    @PutMapping("/{id}")
    public ResponseEntity<SectionDTO> updateSection(
            @PathVariable Long id,
            @RequestBody SectionDTO dto) {
        return ResponseEntity.ok(sectionService.updateSection(id, dto));
    }
}
