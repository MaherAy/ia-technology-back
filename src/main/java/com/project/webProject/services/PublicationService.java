package com.project.webProject.services;

import com.project.webProject.dtos.request.PublicationRequest;
import com.project.webProject.dtos.response.SubmitPublicationResponse;
import com.project.webProject.entities.Domain;
import com.project.webProject.entities.Publication;
import com.project.webProject.entities.Researcher;
import com.project.webProject.enums.PublicationStatus;
import com.project.webProject.repositories.DomainRepository;
import com.project.webProject.repositories.PublicationRepository;
import com.project.webProject.repositories.ResearcherRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;

@Service
public class PublicationService {

    @Autowired
    private PublicationRepository publicationRepository;

    @Autowired
    private DomainRepository domainRepository;

    @Autowired
    private ResearcherRepository researcherRepository;

    @Autowired
    private AIValidationService aiValidationService;

    // CREATE
    public Publication create(PublicationRequest dto) {
        Publication publication = new Publication();
        publication.setTitle(dto.getTitle());
        publication.setAbstractText(dto.getAbstractText());
        publication.setKeywords(dto.getKeywords());
        publication.setDoi(dto.getDoi());
        publication.setPdfUrl(dto.getPdfUrl());
        publication.setJournal(dto.getJournal());
        publication.setImageUrl(dto.getImageUrl());
        publication.setPublicationDate(dto.getPublicationDate());
        publication.setStatus(dto.getStatus() != null ? dto.getStatus() : PublicationStatus.DRAFT);

        // Associer le domaine
        if (dto.getDomainId() != null) {
            Domain domain = domainRepository.findById(dto.getDomainId())
                    .orElseThrow(() -> new RuntimeException("Domaine non trouvé avec id: " + dto.getDomainId()));
            publication.setDomain(domain);
        }

        // Associer les chercheurs
        if (dto.getResearcherIds() != null && !dto.getResearcherIds().isEmpty()) {
            Set<Researcher> researchers = new HashSet<>();
            for (Long researcherId : dto.getResearcherIds()) {
                Researcher researcher = researcherRepository.findById(researcherId)
                        .orElseThrow(() -> new RuntimeException("Chercheur non trouvé avec id: " + researcherId));
                researchers.add(researcher);
            }
            publication.setResearchers(researchers);
        }

        return publicationRepository.save(publication);
    }

    // READ - Find all
    public List<Publication> findAll() {
        return publicationRepository.findAll();
    }

    // READ - Find by id (CORRIGÉE - retourne Publication directement)
    public Publication findById(Long id) {
        return publicationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Publication non trouvée avec id: " + id));
    }

    // READ - Find by status
    public List<Publication> getPublicationsByStatus(PublicationStatus status) {
        return publicationRepository.findByStatus(status);
    }

    // READ - Find by researcher
    public List<Publication> getPublicationsByResearcher(Long researcherId) {
        return publicationRepository.findByResearchersId(researcherId);
    }

    // READ - Find by domain
    public List<Publication> getPublicationsByDomain(Long domainId) {
        return publicationRepository.findByDomainId(domainId);
    }

    // READ - Find by DOI
    public Optional<Publication> getPublicationByDoi(String doi) {
        return publicationRepository.findByDoi(doi);
    }

    // READ - Search by title
    public List<Publication> searchPublicationsByTitle(String title) {
        return publicationRepository.findByTitleContainingIgnoreCase(title);
    }

    // UPDATE - Update publication
    public Publication updatePublication(Long id, PublicationRequest publicationDetails) {
        Publication publication = findById(id);
        publication.setTitle(publicationDetails.getTitle());
        publication.setAbstractText(publicationDetails.getAbstractText());
        publication.setKeywords(publicationDetails.getKeywords());
        publication.setDoi(publicationDetails.getDoi());
        publication.setPdfUrl(publicationDetails.getPdfUrl());
        publication.setJournal(publicationDetails.getJournal());
        publication.setPublicationDate(publicationDetails.getPublicationDate());
        publication.setStatus(publicationDetails.getStatus());
        publication.setImageUrl(publicationDetails.getImageUrl());
        return publicationRepository.save(publication);
    }

    // UPDATE PDF URL
    public Publication updatePdfUrl(Long id, String pdfUrl) {
        Publication publication = findById(id);
        publication.setPdfUrl(pdfUrl);
        return publicationRepository.save(publication);
    }

    // DELETE - Delete by id
    public void deletePublication(Long id) {
        publicationRepository.deleteById(id);
    }

    // DELETE - Delete all
    public void deleteAllPublications() {
        publicationRepository.deleteAll();
    }

    @Transactional
    public Publication uploadPdf(Long id, MultipartFile file) {
        Publication publication = publicationRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Publication not found with id: " + id));

        // Vérifier que c'est bien un PDF
        if (!Objects.requireNonNull(file.getOriginalFilename()).endsWith(".pdf")) {
            throw new RuntimeException("Le fichier doit être un PDF");
        }

        try {
            String uploadDir = System.getProperty("user.dir") + "/uploads/publications/";
            Files.createDirectories(Paths.get(uploadDir));

            String filename = UUID.randomUUID() + "_" + file.getOriginalFilename();
            Files.write(Paths.get(uploadDir + filename), file.getBytes());

            publication.setPdfUrl("/uploads/publications/" + filename);
            return publicationRepository.save(publication);

        } catch (IOException e) {
            throw new RuntimeException("Échec de l'upload du PDF", e);
        }
    }

    @Transactional
    public Publication uploadImage(Long id, MultipartFile file) {
        Publication publication = publicationRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Publication not found with id: " + id));

        // Vérifier que c'est bien une image
        if (!Objects.requireNonNull(file.getOriginalFilename()).endsWith(".jpg") ||
                !Objects.requireNonNull(file.getOriginalFilename()).endsWith(".png") ||
                !Objects.requireNonNull(file.getOriginalFilename()).endsWith(".jpeg")) {
            throw new RuntimeException("Le fichier doit être une image de type .jpg / .png / .jpeg");
        }

        try {
            String uploadDir = System.getProperty("user.dir") + "/uploads/publications/images";
            Files.createDirectories(Paths.get(uploadDir));

            String filename = UUID.randomUUID() + "_" + file.getOriginalFilename();
            Files.write(Paths.get(uploadDir + filename), file.getBytes());

            publication.setPdfUrl("/uploads/publications/images" + filename);
            return publicationRepository.save(publication);

        } catch (IOException e) {
            throw new RuntimeException("Échec de l'upload du PDF", e);
        }
    }

    public Publication validatePublication(Long id) {
        Publication publication = publicationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Publication not found with id: " + id));

        // Accept both DRAFT (direct admin validation) and PENDING_REVIEW (after AI validation)
        if (publication.getStatus() != PublicationStatus.DRAFT
                && publication.getStatus() != PublicationStatus.PENDING_REVIEW) {
            throw new IllegalStateException(
                    "Only DRAFT or PENDING_REVIEW publications can be validated. Current status: "
                    + publication.getStatus());
        }

        // Vérifier que les champs obligatoires sont remplis (optionnel)
        if (publication.getTitle() == null || publication.getTitle().trim().isEmpty()) {
            throw new IllegalStateException("Publication title is required for validation");
        }

        // Changer le statut à PUBLISHED
        publication.setStatus(PublicationStatus.PUBLISHED);

        return publicationRepository.save(publication);
    }
    
    public Publication archivePublication(Long id) {
        Publication publication = publicationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Publication not found with id: " + id));

        publication.setStatus(PublicationStatus.ARCHIVED);
        return publicationRepository.save(publication);
    }

    /**
     * Full AI submission pipeline:
     *   1. If abstract is empty → generate it, save, return early (user must resubmit).
     *   2. LLM quality check → reject with feedback if score < threshold.
     *   3. Embedding generation + duplicate detection → reject if similarity > threshold.
     *   4. All checks pass → status set to PENDING_REVIEW.
     *
     * The method is @Transactional so that lazy-loaded relationships (e.g. domain)
     * remain accessible throughout the AI service calls.
     */
    @Transactional
    public SubmitPublicationResponse submitForReview(Long id) {
        Publication pub = findById(id);

        if (pub.getStatus() != PublicationStatus.DRAFT) {
            throw new IllegalStateException(
                    "Only DRAFT publications can be submitted. Current status: " + pub.getStatus());
        }

        // Step 0: abstract auto-generation
        if (pub.getAbstractText() == null || pub.getAbstractText().isBlank()) {
            String generated = aiValidationService.generateAbstract(pub);
            pub.setAbstractText(generated);
            publicationRepository.save(pub);

            return SubmitPublicationResponse.builder()
                    .publicationId(pub.getId())
                    .currentStatus(pub.getStatus())
                    .abstractAutoGenerated(true)
                    .generatedAbstract(generated)
                    .outcome("ABSTRACT_GENERATED")
                    .build();
        }

        // Step 1: LLM quality validation
        AIValidationService.LLMValidationResult llmResult = aiValidationService.validateWithLLM(pub);

        if (!llmResult.isPassed()) {
            return SubmitPublicationResponse.builder()
                    .publicationId(pub.getId())
                    .currentStatus(pub.getStatus())
                    .abstractAutoGenerated(false)
                    .llmScore(llmResult.getScore())
                    .llmFeedback(llmResult.getFeedback())
                    .llmDetails(llmResult.getDetails())
                    .outcome("LLM_REJECTED")
                    .build();
        }

        // Step 2: duplicate detection via Jaccard text similarity (no external API)
        AIValidationService.DuplicateCheckResult dupResult = aiValidationService.checkDuplicate(pub);

        if (dupResult.isDuplicate()) {
            return SubmitPublicationResponse.builder()
                    .publicationId(pub.getId())
                    .currentStatus(pub.getStatus())
                    .abstractAutoGenerated(false)
                    .llmScore(llmResult.getScore())
                    .llmFeedback(llmResult.getFeedback())
                    .llmDetails(llmResult.getDetails())
                    .maxSimilarityScore(dupResult.getMaxSimilarity())
                    .duplicatePublicationId(dupResult.getSimilarPublicationId())
                    .outcome("DUPLICATE_REJECTED")
                    .build();
        }

        // All checks passed
        pub.setStatus(PublicationStatus.PENDING_REVIEW);
        publicationRepository.save(pub);

        return SubmitPublicationResponse.builder()
                .publicationId(pub.getId())
                .currentStatus(PublicationStatus.PENDING_REVIEW)
                .abstractAutoGenerated(false)
                .llmScore(llmResult.getScore())
                .llmFeedback(llmResult.getFeedback())
                .llmDetails(llmResult.getDetails())
                .maxSimilarityScore(dupResult.getMaxSimilarity())
                .outcome("ACCEPTED")
                .build();
    }

    /**
     * Standalone abstract generation. Can be called at any time before submission.
     * Does not change the publication status.
     */
    @Transactional
    public SubmitPublicationResponse generateAbstractForPublication(Long id) {
        Publication pub = findById(id);
        String generated = aiValidationService.generateAbstract(pub);
        pub.setAbstractText(generated);
        publicationRepository.save(pub);

        return SubmitPublicationResponse.builder()
                .publicationId(pub.getId())
                .currentStatus(pub.getStatus())
                .abstractAutoGenerated(true)
                .generatedAbstract(generated)
                .outcome("ABSTRACT_GENERATED")
                .build();
    }
}