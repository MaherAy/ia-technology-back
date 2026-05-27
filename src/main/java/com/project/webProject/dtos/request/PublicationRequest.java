// dto/request/PublicationRequestDTO.java
package com.project.webProject.dtos.request;

import com.project.webProject.enums.PublicationStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;
import java.util.Set;

@Data
public class PublicationRequest {

    @NotBlank(message = "Le titre est obligatoire")
    @Size(max = 255, message = "Le titre ne peut pas dépasser 255 caractères")
    private String title;

    private String abstractText;

    private String keywords;

    @Size(max = 100)
    private String doi;

    @Size(max = 255)
    private String pdfUrl;

    @Size(max = 255)
    private String imageUrl;

    @Size(max = 255)
    private String journal;

    private LocalDate publicationDate;

    private PublicationStatus status;

    private Long domainId;  // ID du domaine

    private Set<Long> researcherIds;  // IDs des chercheurs associés
}