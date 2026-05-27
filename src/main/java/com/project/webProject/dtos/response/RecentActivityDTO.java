package com.project.webProject.dtos.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecentActivityDTO {
    private String type;         // "PUBLICATION_ADDED", "PROFILE_UPDATED", "DOMAIN_CREATED", "PUBLICATION_UPDATED"
    private String title;        // e.g. "Nouvelle publication ajoutée"
    private String description;  // e.g. "Par Dr. Martin"
    private LocalDateTime createdAt;
}
