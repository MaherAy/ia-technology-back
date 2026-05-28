package com.project.webProject.controllers;

import com.project.webProject.dtos.response.ApiResponse;
import com.project.webProject.dtos.response.SectionDTO;
import com.project.webProject.services.SectionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sections")
@RequiredArgsConstructor
public class SectionController {

    private final SectionService sectionService;

    // SectionPublicController

    @GetMapping
    public ResponseEntity<ApiResponse<List<SectionDTO>>> getDisplayedSections() {
        List<SectionDTO> sections = sectionService.getDisplayedSections();
        return ResponseEntity.ok(ApiResponse.success(sections, "Displayed sections retrieved successfully"));
    }

}