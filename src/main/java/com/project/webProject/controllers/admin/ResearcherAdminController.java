package com.project.webProject.controllers.admin;

import com.project.webProject.dtos.request.ResearcherRequestDTO;
import com.project.webProject.entities.Researcher;
import com.project.webProject.services.ResearcherService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/researchers")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class ResearcherAdminController {

    private final ResearcherService researcherService;

    // Ajouter un chercheur
    @PostMapping
    public ResponseEntity<Researcher> createResearcher(@RequestBody ResearcherRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(researcherService.createResearcher(dto));
    }

    // Modifier un chercheur
    @PutMapping("/{id}")
    public ResponseEntity<Researcher> updateResearcher(@PathVariable Long id, @RequestBody ResearcherRequestDTO dto) {
        return ResponseEntity.ok(researcherService.updateResearcher(id, dto));
    }

    // Supprimer un chercheur
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteResearcher(@PathVariable Long id) {
        researcherService.deleteResearcher(id);
        return ResponseEntity.noContent().build();
    }

    // Visualiser tous les chercheurs
    @GetMapping
    public ResponseEntity<List<Researcher>> getAllResearchers() {
        return ResponseEntity.ok(researcherService.getAllResearchers());
    }

    // Visualiser profil détaillé d'un chercheur
    @GetMapping("/{id}")
    public ResponseEntity<Researcher> getResearcherById(@PathVariable Long id) {
        return ResponseEntity.ok(researcherService.getResearcherById(id));
    }

    // Recherche par nom
    @GetMapping("/search")
    public ResponseEntity<List<Researcher>> searchResearchersByName(@RequestParam String firstName, @RequestParam String lastName) {
        return ResponseEntity.ok(researcherService.searchResearchers(firstName));
    }

    // Recherche par domaine
    @GetMapping("/domain/{domainId}")
    public ResponseEntity<List<Researcher>> getResearchersByDomain(@PathVariable Long domainId) {
        return ResponseEntity.ok(researcherService.getResearchersByDomain(domainId));
    }
}