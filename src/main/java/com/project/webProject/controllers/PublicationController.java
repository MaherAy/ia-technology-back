package com.project.webProject.controllers;

import com.project.webProject.dtos.response.ApiResponse;
import com.project.webProject.entities.Publication;
import com.project.webProject.enums.PublicationStatus;
import com.project.webProject.services.InteractionService;
import com.project.webProject.services.PublicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/publications")
@CrossOrigin(origins = "*", maxAge = 3600)
@RequiredArgsConstructor
public class PublicationController {

    private final PublicationService publicationService;
    private final InteractionService interactionService;
    @GetMapping
    public ResponseEntity<ApiResponse<List<Publication>>> getAllPublications() {
        List<Publication> publications = publicationService.findAll();
        return ResponseEntity.ok(ApiResponse.success(publications, "Publications retrieved successfully"));
    }
    // GET all displayed publications
    @GetMapping("/displayed")
    public ResponseEntity<ApiResponse<List<Publication>>> getDisplayedPublications() {
        return ResponseEntity.ok(ApiResponse.success(publicationService.displayedPublication(),"displayed publications retrieved successfully"));
    }

   /* @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Publication>> getPublicationById(@PathVariable Long id) {
        Publication publication = publicationService.findById(id);
        return ResponseEntity.ok(ApiResponse.success(publication, "Publication retrieved successfully"));
    }*/
    @GetMapping("/{id}")
    public ResponseEntity<Publication> getPublication(
            @PathVariable Long id,
            @RequestHeader(value = "X-User-Id", required = false) Long userId
    ) {
        Publication pub = publicationService.findById(id);

        if (userId != null) {
            interactionService.recordInteraction(userId, id, "VIEW");
        }

        return ResponseEntity.ok(pub);
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<ApiResponse<List<Publication>>> getPublicationsByStatus(@PathVariable PublicationStatus status) {
        List<Publication> publications = publicationService.getPublicationsByStatus(status);
        return ResponseEntity.ok(ApiResponse.success(publications, "Publications retrieved successfully"));
    }

    @GetMapping("/researcher/{researcherId}")
    public ResponseEntity<ApiResponse<List<Publication>>> getPublicationsByResearcher(@PathVariable Long researcherId) {
        List<Publication> publications = publicationService.getPublicationsByResearcher(researcherId);
        return ResponseEntity.ok(ApiResponse.success(publications, "Publications retrieved successfully"));
    }

    @GetMapping("/domain/{domainId}")
    public ResponseEntity<ApiResponse<List<Publication>>> getPublicationsByDomain(@PathVariable Long domainId) {
        List<Publication> publications = publicationService.getPublicationsByDomain(domainId);
        return ResponseEntity.ok(ApiResponse.success(publications, "Publications retrieved successfully"));
    }

    @GetMapping("/doi")
    public ResponseEntity<ApiResponse<Publication>> getPublicationByDoi(@RequestParam String value) {
        Optional<Publication> publication = publicationService.getPublicationByDoi(value);
        return publication
                .map(p -> ResponseEntity.ok(ApiResponse.success(p, "Publication retrieved successfully")))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error("Publication not found for DOI: " + value)));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<Publication>>> searchPublicationsByTitle(@RequestParam String keyword) {
        List<Publication> publications = publicationService.searchPublicationsByTitle(keyword);
        return ResponseEntity.ok(ApiResponse.success(publications, "Search completed successfully"));
    }
}

