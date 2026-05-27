package com.project.webProject.controllers;

import com.project.webProject.dtos.response.StatsSummaryDTO;
import com.project.webProject.services.StatsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/home-page")
@RequiredArgsConstructor
public class HomePageController {
    private final StatsService statsService;

    @GetMapping("/stats/summary")
    public ResponseEntity<StatsSummaryDTO> getStatsSummary() {
        return ResponseEntity.ok(statsService.getStatsSummary());
    }
}
