package com.project.webProject.controllers.admin;

import com.project.webProject.dtos.request.DomainRequest;
import com.project.webProject.entities.Domain;
import com.project.webProject.services.DomainService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/domains")
@RequiredArgsConstructor
public class DomainAdminController {

    private final DomainService domainService;

    // Ajouter un domaine
    @PostMapping
    @SecurityRequirement(name = "Bearer Authentication")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Domain> createDomain(@RequestBody DomainRequest dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(domainService.createDomain(dto));
    }

    // Modifier un domaine
    @PutMapping("/{id}")
    @SecurityRequirement(name = "Bearer Authentication")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Domain> updateDomain(@PathVariable Long id, @RequestBody DomainRequest dto) {
        return ResponseEntity.ok(domainService.updateDomain(id, dto));
    }

    // Supprimer un domaine
    @DeleteMapping("/{id}")
    @SecurityRequirement(name = "Bearer Authentication")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteDomain(@PathVariable Long id) {
        domainService.deleteDomain(id);
        return ResponseEntity.noContent().build();
    }

    // Visualiser tous les domaines
    @GetMapping
    public ResponseEntity<List<Domain>> getAllDomains() {
        return ResponseEntity.ok(domainService.getAllDomains());
    }

    // Recherche par nom
    @GetMapping("/search")
    public ResponseEntity<List<Domain>> searchDomainsByName(@RequestParam String name) {
        return ResponseEntity.ok(domainService.searchDomains(name));
    }
}