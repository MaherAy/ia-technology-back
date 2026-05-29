package com.project.webProject.dtos.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StatsSummaryDTO {
    private long totalAnnouncements;
    private long totalPublications;
    private long totalResearchers;
    private long totalDomains;
}
