// dto/request/ResearcherRequestDTO.java
package com.project.webProject.dtos.request;

import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.Set;

@Data
public class ResearcherRequest {

    private UserRequest user;

    @Size(max = 100)
    private String institution;

    @Size(max = 100)
    private String position;

    @Size(max = 65535)
    private String bio;

    @Size(max = 255)
    private String photoUrl;

    @Size(max = 100)
    private String orcidId;

    private Set<Long> domainIds;  // IDs des domaines à associer

    private Long userId;  // ID de l'utilisateur associé (optionnel)
}