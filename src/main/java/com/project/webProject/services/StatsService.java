package com.project.webProject.services;


import com.project.webProject.dtos.response.*;
import com.project.webProject.entities.Publication;
import com.project.webProject.repositories.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StatsService {

    private final PublicationRepository publicationRepository;
    private final ResearcherRepository researcherRepository;
    private final DomainRepository domainRepository;
    private final UserRepository userRepository;
    private final AnnouncementRepository announcementRepository;


    // ── Full dashboard snapshot ───────────────────────────────────────────────

    public DashboardResponseDTO getDashboard(int topN, int activityLimit) {
        return DashboardResponseDTO.builder()
                .stats(getStats())
                .recentActivities(getRecentActivities(activityLimit))
                .topResearchers(getTopResearchers(topN))
                .build();
    }

    // ── Stats cards ───────────────────────────────────────────────────────────

    public DashboardStatsDTO getStats() {
        return DashboardStatsDTO.builder()
                .totalResearchers(researcherRepository.count())
                .totalDomains(domainRepository.count())
                .totalPublications(publicationRepository.count())
                .activeAccounts(userRepository.countByEnabledTrue())
                .build();
    }

    // ── Recent activity feed ──────────────────────────────────────────────────

    public List<RecentActivityDTO> getRecentActivities(int limit) {
        List<RecentActivityDTO> activities = new ArrayList<>();

        // New publications
        publicationRepository.findTop10ByOrderByCreatedAtDesc().forEach(p -> {
            String authorName = resolveAuthorName(p);
            activities.add(RecentActivityDTO.builder()
                    .type("PUBLICATION_ADDED")
                    .title("Nouvelle publication ajoutée")
                    .description("Par " + authorName)
                    .createdAt(p.getCreatedAt())
                    .build());
        });

        // Modified publications (updatedAt > createdAt means it was edited)
        publicationRepository.findRecentlyUpdated().forEach(p -> {
            String authorName = resolveAuthorName(p);
            activities.add(RecentActivityDTO.builder()
                    .type("PUBLICATION_UPDATED")
                    .title("Publication modifiée")
                    .description("Par " + authorName)
                    .createdAt(p.getUpdatedAt())
                    .build());
        });

        // Sort all events by date descending and take the top N
        return activities.stream()
                .sorted(Comparator.comparing(RecentActivityDTO::getCreatedAt).reversed())
                .limit(limit)
                .toList();
    }

    // ── Top researchers ───────────────────────────────────────────────────────

    public List<TopResearcherDTO> getTopResearchers(int topN) {
        return researcherRepository.findTopResearchers(PageRequest.of(0, topN));
    }

    // ── Helper ────────────────────────────────────────────────────────────────

    /**
     * Tries to resolve the display name of the first researcher linked to a
     * publication, falling back to "Inconnu" if the relation is absent.
     */
    private String resolveAuthorName(Publication p) {
        return p.getResearchers().stream()
                .findFirst()
                .map(r -> {
                    if (r.getUser() != null) {
                        return "Dr. " + r.getUser().getLastName();
                    }
                    return "Dr. " + r.getId(); // fallback
                })
                .orElse("Inconnu");
    }
    public StatsSummaryDTO getStatsSummary() {
        long publications = publicationRepository.count();
        long researchers  = researcherRepository.count();
        long domains      = domainRepository.count();
        long annoucements = announcementRepository.count();
        return StatsSummaryDTO.builder()
                .totalPublications(publications)
                .totalResearchers(researchers)
                .totalDomains(domains)
                .totalAnnouncements(annoucements)
                .build();
    }

}
