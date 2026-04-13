package com.project.webProject.controllers.admin;

import com.project.webProject.dtos.request.PublicationRequestDTO;
import com.project.webProject.entities.Publication;
import com.project.webProject.services.PublicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/publications")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class PublicationAdminController {

    private final PublicationService publicationService;

    // Lister toutes les publications
    @GetMapping
    public ResponseEntity<List<Publication>> getAllPublications() {
        return ResponseEntity.ok(publicationService.findAll());
    }

    // Détail d'une publication
    @GetMapping("/{id}")
    public ResponseEntity<Publication> getPublicationById(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(publicationService.findById(id));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // Ajouter une publication
    @PostMapping
    public ResponseEntity<Publication> createPublication(@RequestBody PublicationRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(publicationService.create(dto));
    }

    // Modifier une publication
    @PutMapping("/{id}")
    public ResponseEntity<Publication> updatePublication(@PathVariable Long id, @RequestBody PublicationRequestDTO dto) {
        return ResponseEntity.ok(publicationService.updatePublication(id, dto));
    }

    // Supprimer une publication
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePublication(@PathVariable Long id) {
        publicationService.deletePublication(id);
        return ResponseEntity.noContent().build();
    }

    // Upload de document (PDF)
    @PostMapping("/{id}/upload")
    public ResponseEntity<Publication> uploadPdf(@PathVariable Long id, @RequestParam String pdfUrl) {
        return ResponseEntity.ok(publicationService.updatePdfUrl(id, pdfUrl));
    }
}