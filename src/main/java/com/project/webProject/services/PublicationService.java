package com.project.webProject.services;

import com.project.webProject.dtos.request.PublicationRequestDTO;
import com.project.webProject.entities.Domain;
import com.project.webProject.entities.Publication;
import com.project.webProject.entities.Researcher;
import com.project.webProject.enums.PublicationStatus;
import com.project.webProject.repositories.DomainRepository;
import com.project.webProject.repositories.PublicationRepository;
import com.project.webProject.repositories.ResearcherRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class PublicationService {

    @Autowired
    private PublicationRepository publicationRepository;

    @Autowired
    private DomainRepository domainRepository;

    @Autowired
    private ResearcherRepository researcherRepository;

    // CREATE
    public Publication create(PublicationRequestDTO dto) {
        Publication publication = new Publication();
        publication.setTitle(dto.getTitle());
        publication.setAbstractText(dto.getAbstractText());
        publication.setKeywords(dto.getKeywords());
        publication.setDoi(dto.getDoi());
        publication.setPdfUrl(dto.getPdfUrl());
        publication.setJournal(dto.getJournal());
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
    public Publication updatePublication(Long id, PublicationRequestDTO publicationDetails) {
        Publication publication = findById(id);
        publication.setTitle(publicationDetails.getTitle());
        publication.setAbstractText(publicationDetails.getAbstractText());
        publication.setKeywords(publicationDetails.getKeywords());
        publication.setDoi(publicationDetails.getDoi());
        publication.setPdfUrl(publicationDetails.getPdfUrl());
        publication.setJournal(publicationDetails.getJournal());
        publication.setPublicationDate(publicationDetails.getPublicationDate());
        publication.setStatus(publicationDetails.getStatus());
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
}