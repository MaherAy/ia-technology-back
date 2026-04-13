package com.project.webProject.controllers;

import com.project.webProject.dtos.request.PublicationRequest;
import com.project.webProject.entities.Publication;
import com.project.webProject.enums.PublicationStatus;
import com.project.webProject.services.PublicationService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/publications")
@CrossOrigin(origins = "*", maxAge = 3600)
@SecurityRequirement(name = "Bearer Authentication")
public class PublicationController {

    @Autowired
    private PublicationService publicationService;

    // CREATE - POST /api/publications
    @PostMapping
    public ResponseEntity<Publication> createPublication(@RequestBody PublicationRequest publication) {
        Publication createdPublication = publicationService.create(publication);
        return new ResponseEntity<>(createdPublication, HttpStatus.CREATED);
    }

    // READ - GET /api/publications
    @GetMapping
    public ResponseEntity<List<Publication>> getAllPublications() {
        List<Publication> publications = publicationService.findAll();
        return new ResponseEntity<>(publications, HttpStatus.OK);
    }

    // READ - GET /api/publications/{id}
    @GetMapping("/{id}")
    public ResponseEntity<Publication> getPublicationById(@PathVariable Long id) {
        try {
            Publication publication = publicationService.findById(id);
            return new ResponseEntity<>(publication, HttpStatus.OK);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    // READ - GET /api/publications/status/{status}
    @GetMapping("/status/{status}")
    public ResponseEntity<List<Publication>> getPublicationsByStatus(@PathVariable PublicationStatus status) {
        List<Publication> publications = publicationService.getPublicationsByStatus(status);
        return new ResponseEntity<>(publications, HttpStatus.OK);
    }

    // READ - GET /api/publications/researcher/{researcherId}
    @GetMapping("/researcher/{researcherId}")
    public ResponseEntity<List<Publication>> getPublicationsByResearcher(@PathVariable Long researcherId) {
        List<Publication> publications = publicationService.getPublicationsByResearcher(researcherId);
        return new ResponseEntity<>(publications, HttpStatus.OK);
    }

    // READ - GET /api/publications/domain/{domainId}
    @GetMapping("/domain/{domainId}")
    public ResponseEntity<List<Publication>> getPublicationsByDomain(@PathVariable Long domainId) {
        List<Publication> publications = publicationService.getPublicationsByDomain(domainId);
        return new ResponseEntity<>(publications, HttpStatus.OK);
    }

    // READ - GET /api/publications/doi?value=10.1000/xyz123
    @GetMapping("/doi")
    public ResponseEntity<Publication> getPublicationByDoi(@RequestParam String value) {
        Optional<Publication> publication = publicationService.getPublicationByDoi(value);
        return publication.map(value2 -> new ResponseEntity<>(value2, HttpStatus.OK))
                .orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    // READ - GET /api/publications/search?keyword=...
    @GetMapping("/search")
    public ResponseEntity<List<Publication>> searchPublicationsByTitle(@RequestParam String keyword) {
        List<Publication> publications = publicationService.searchPublicationsByTitle(keyword);
        return new ResponseEntity<>(publications, HttpStatus.OK);
    }

    // UPDATE - PUT /api/publications/{id}
    @PutMapping("/{id}")
    public ResponseEntity<Publication> updatePublication(@PathVariable Long id,
                                                         @RequestBody PublicationRequest publicationDetails) {
        Publication updatedPublication = publicationService.updatePublication(id, publicationDetails);
        if (updatedPublication != null) {
            return new ResponseEntity<>(updatedPublication, HttpStatus.OK);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }
    // DELETE - DELETE /api/publications/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePublication(@PathVariable Long id) {
        publicationService.deletePublication(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    // DELETE - DELETE /api/publications
    @DeleteMapping
    public ResponseEntity<Void> deleteAllPublications() {
        publicationService.deleteAllPublications();
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}

