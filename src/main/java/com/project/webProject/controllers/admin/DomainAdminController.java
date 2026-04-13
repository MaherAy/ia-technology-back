package com.project.webProject.controllers.admin;

import com.project.webProject.dtos.request.DomainRequestDTO;
import com.project.webProject.entities.Domain;
import com.project.webProject.services.DomainService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/domains")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class DomainAdminController {

    private final DomainService domainService;

    // Ajouter un domaine
    @PostMapping
    public ResponseEntity<Domain> createDomain(@RequestBody DomainRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(domainService.createDomain(dto));
    }

    // Modifier un domaine
    @PutMapping("/{id}")
    public ResponseEntity<Domain> updateDomain(@PathVariable Long id, @RequestBody DomainRequestDTO dto) {
        return ResponseEntity.ok(domainService.updateDomain(id, dto));
    }

    // Supprimer un domaine
    @DeleteMapping("/{id}")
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