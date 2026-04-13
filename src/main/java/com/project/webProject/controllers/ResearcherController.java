package com.project.webProject.controllers;

import com.project.webProject.entities.Researcher;
import com.project.webProject.services.ResearcherService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/researchers")
@CrossOrigin(origins = "*", maxAge = 3600)
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer Authentication")
public class ResearcherController {

    private final ResearcherService researcherService;

    // GET /api/researchers
    @GetMapping
    public ResponseEntity<List<Researcher>> getAllResearchers() {
        return ResponseEntity.ok(researcherService.getAllResearchers());
    }

    // GET /api/researchers/{id}
    @GetMapping("/{id}")
    public ResponseEntity<Researcher> getResearcherById(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(researcherService.getResearcherById(id));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    // GET /api/researchers/search?keyword=...
    @GetMapping("/search")
    public ResponseEntity<List<Researcher>> searchResearchers(@RequestParam String keyword) {
        return ResponseEntity.ok(researcherService.searchResearchers(keyword));
    }

    // GET /api/researchers/domain/{domainId}
    @GetMapping("/domain/{domainId}")
    public ResponseEntity<List<Researcher>> getResearchersByDomain(@PathVariable Long domainId) {
        return ResponseEntity.ok(researcherService.getResearchersByDomain(domainId));
    }
}
