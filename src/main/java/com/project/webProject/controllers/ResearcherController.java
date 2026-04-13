package com.project.webProject.controllers;

import com.project.webProject.dtos.response.ApiResponse;
import com.project.webProject.entities.Researcher;
import com.project.webProject.services.ResearcherService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/researchers")
@CrossOrigin(origins = "*", maxAge = 3600)
@RequiredArgsConstructor
public class ResearcherController {

    private final ResearcherService researcherService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<Researcher>>> getAllResearchers() {
        List<Researcher> researchers = researcherService.getAllResearchers();
        return ResponseEntity.ok(ApiResponse.success(researchers, "Researchers retrieved successfully"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Researcher>> getResearcherById(@PathVariable Long id) {
        Researcher researcher = researcherService.getResearcherById(id);
        return ResponseEntity.ok(ApiResponse.success(researcher, "Researcher retrieved successfully"));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<Researcher>>> searchResearchersByName(
            @RequestParam String keyword) {
        List<Researcher> researchers = researcherService.searchResearchers(keyword);
        return ResponseEntity.ok(ApiResponse.success(researchers, "Search completed successfully"));
    }

    @GetMapping("/domain/{name}")
    public ResponseEntity<ApiResponse<List<Researcher>>> getResearchersByDomain(@PathVariable String name) {
        List<Researcher> researchers = researcherService.getResearchersByDomain(name);
        return ResponseEntity.ok(ApiResponse.success(researchers, "Researchers by domain retrieved successfully"));
    }
}
