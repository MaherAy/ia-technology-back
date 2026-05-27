package com.project.webProject.controllers.secured;

import com.project.webProject.dtos.response.DashboardResponseDTO;
import com.project.webProject.dtos.response.DashboardStatsDTO;
import com.project.webProject.dtos.response.RecentActivityDTO;
import com.project.webProject.dtos.response.TopResearcherDTO;
import com.project.webProject.services.DashboardService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer Authentication")
@PreAuthorize("hasAnyRole('ADMIN', 'MODERATOR','USER')")
public class DashboardController {

    private final DashboardService dashboardService;

    /**
     * GET /api/admin/dashboard
     *
     * Returns the full dashboard payload in a single call:
     *   - stats cards (researchers, domains, publications, active accounts)
     *   - recent activity feed  (default: last 5 events)
     *   - top researchers       (default: top 3)
     *
     * Query params:
     *   topN          – how many top researchers to return   (default 3)
     *   activityLimit – max recent-activity events           (default 5)
     */
    @GetMapping("/admin/all")
    public ResponseEntity<DashboardResponseDTO> getDashboard(
            @RequestParam(defaultValue = "3")  int topN,
            @RequestParam(defaultValue = "5") int activityLimit) {

        return ResponseEntity.ok(dashboardService.getDashboard(topN, activityLimit));
    }

}
