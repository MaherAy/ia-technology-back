package com.project.webProject.controllers;

import com.project.webProject.dtos.request.DomainRequest;
import com.project.webProject.entities.Domain;
import com.project.webProject.services.DomainService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/domains")
@CrossOrigin(origins = "*", maxAge = 3600)
@SecurityRequirement(name = "Bearer Authentication")
public class DomainController {

    @Autowired
    private DomainService domainService;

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

}