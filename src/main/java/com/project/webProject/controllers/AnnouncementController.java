package com.project.webProject.controllers;

import com.project.webProject.dtos.response.ApiResponse;
import com.project.webProject.entities.Announcement;
import com.project.webProject.entities.Domain;
import com.project.webProject.services.AnnouncementService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/announcements")
@RequiredArgsConstructor
public class AnnouncementController {

    private final AnnouncementService announcementService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<Announcement>>> getAll() {
        return ResponseEntity.ok(ApiResponse.success(
                announcementService.getAll(), "Announcements retrieved successfully"));
    }

    // GET all displayed publications
    @GetMapping("/displayed")
    public ResponseEntity<ApiResponse<List<Announcement>>> getDisplayedAnnoucements() {
        return ResponseEntity.ok(ApiResponse.success(announcementService.displayedAnnoucements(),"displayed publications retrieved successfully"));
    }

    @GetMapping("/latest")
    public ResponseEntity<ApiResponse<List<Announcement>>> getLatest() {
        return ResponseEntity.ok(ApiResponse.success(
                announcementService.getLatest(), "Latest announcements retrieved successfully"));
    }

    @GetMapping("/pinned")
    public ResponseEntity<ApiResponse<List<Announcement>>> getPinned() {
        return ResponseEntity.ok(ApiResponse.success(
                announcementService.getPinned(), "Pinned announcements retrieved successfully"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Announcement>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(
                announcementService.getById(id), "Announcement retrieved successfully"));
    }


}