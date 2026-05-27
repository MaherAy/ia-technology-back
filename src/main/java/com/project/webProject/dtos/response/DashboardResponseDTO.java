package com.project.webProject.dtos.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardResponseDTO {
    private DashboardStatsDTO stats;
    private List<RecentActivityDTO> recentActivities;
    private List<TopResearcherDTO> topResearchers;
}
