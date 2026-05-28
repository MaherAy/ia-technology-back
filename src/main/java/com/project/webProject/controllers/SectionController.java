package com.project.webProject.controllers;

import com.project.webProject.dtos.response.SectionDTO;
import com.project.webProject.services.SectionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sections")
@RequiredArgsConstructor
public class SectionController {

    private final SectionService sectionService;

    // Endpoint public → appelé par le front pour la home
    @GetMapping("/displayed")
    public ResponseEntity<List<SectionDTO>> getDisplayedSections() {
        return ResponseEntity.ok(sectionService.getDisplayedSections());
    }

    // Endpoint modérateur → liste complète pour le panel
    @GetMapping
    // @PreAuthorize("hasRole('MODERATEUR')") // décommenter quand auth prête
    public ResponseEntity<List<SectionDTO>> getAllSections() {
        return ResponseEntity.ok(sectionService.getAllSections());
    }

}