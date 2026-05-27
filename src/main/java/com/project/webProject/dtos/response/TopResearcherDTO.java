package com.project.webProject.dtos.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TopResearcherDTO {
    private Long id;
    private String fullName;       // firstName + lastName from User
    private String domain;         // primary domain name
    private long publicationCount;
}
