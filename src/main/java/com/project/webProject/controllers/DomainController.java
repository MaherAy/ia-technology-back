package com.project.webProject.controllers;

import com.project.webProject.dtos.response.ApiResponse;
import com.project.webProject.entities.Domain;
import com.project.webProject.entities.Researcher;
import com.project.webProject.services.DomainService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/domains")
@CrossOrigin(origins = "*", maxAge = 3600)
@RequiredArgsConstructor
public class DomainController {

    private final DomainService domainService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<Domain>>> getAllDomains() {
        List<Domain> domains = domainService.getAllDomains();
        return ResponseEntity.ok(ApiResponse.success(domains, "Domains retrieved successfully"));
    }

    // GET all displayed publications
    @GetMapping("/displayed")
    public ResponseEntity<ApiResponse<List<Domain>>> getDisplayedDomains() {
        return ResponseEntity.ok(ApiResponse.success(domainService.displayedDomains(),"displayed publications retrieved successfully"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Domain>> getDomainById(@PathVariable Long id) {
        Domain domain = domainService.getDomainById(id);
        return ResponseEntity.ok(ApiResponse.success(domain, "Domain retrieved successfully"));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<Domain>>> searchDomains(@RequestParam String keyword) {
        List<Domain> domains = domainService.searchDomains(keyword);
        return ResponseEntity.ok(ApiResponse.success(domains, "Search completed successfully"));
    }
}
