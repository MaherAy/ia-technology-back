package com.project.webProject.controllers;

import com.project.webProject.dtos.request.DomainRequestDTO;
import com.project.webProject.entities.Domain;
import com.project.webProject.services.DomainService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/domains")
@CrossOrigin(origins = "*", maxAge = 3600)
public class DomainController {

    @Autowired
    private DomainService domainService;

    // CREATE - POST /api/domains
    @PostMapping
    public ResponseEntity<Domain> createDomain(@RequestBody DomainRequestDTO dto) {
        Domain createdDomain = domainService.createDomain(dto);
        return new ResponseEntity<>(createdDomain, HttpStatus.CREATED);
    }

    // READ - GET /api/domains
    @GetMapping
    public ResponseEntity<List<Domain>> getAllDomains() {
        List<Domain> domains = domainService.getAllDomains();
        return new ResponseEntity<>(domains, HttpStatus.OK);
    }

    // READ - GET /api/domains/{id}
    @GetMapping("/{id}")
    public ResponseEntity<Domain> getDomainById(@PathVariable Long id) {
        try {
            Domain domain = domainService.getDomainById(id);
            return new ResponseEntity<>(domain, HttpStatus.OK);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    // READ - GET /api/domains/search?keyword=...
    @GetMapping("/search")
    public ResponseEntity<List<Domain>> searchDomains(@RequestParam String keyword) {
        List<Domain> domains = domainService.searchDomains(keyword);
        return new ResponseEntity<>(domains, HttpStatus.OK);
    }

    // UPDATE - PUT /api/domains/{id}
    @PutMapping("/{id}")
    public ResponseEntity<Domain> updateDomain(@PathVariable Long id, @RequestBody DomainRequestDTO dto) {
        try {
            Domain updatedDomain = domainService.updateDomain(id, dto);
            return new ResponseEntity<>(updatedDomain, HttpStatus.OK);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    // DELETE - DELETE /api/domains/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDomain(@PathVariable Long id) {
        try {
            domainService.deleteDomain(id);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }
}