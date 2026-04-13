// services/ResearcherService.java
package com.project.webProject.services;

import com.project.webProject.dtos.request.ResearcherRequestDTO;
import com.project.webProject.entities.Domain;
import com.project.webProject.entities.Researcher;
import com.project.webProject.entities.User;
import com.project.webProject.repositories.DomainRepository;
import com.project.webProject.repositories.ResearcherRepository;
import com.project.webProject.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ResearcherService {

    private final ResearcherRepository researcherRepository;
    private final DomainRepository domainRepository;
    private final UserRepository userRepository;

    // CRUD - Create
    public Researcher createResearcher(ResearcherRequestDTO dto) {
        log.info("Création d'un nouveau chercheur");

        Researcher researcher = Researcher.builder()
                .institution(dto.getInstitution())
                .position(dto.getPosition())
                .bio(dto.getBio())
                .photoUrl(dto.getPhotoUrl())
                .orcidId(dto.getOrcidId())
                .build();

        // Associer les domaines
        if (dto.getDomainIds() != null && !dto.getDomainIds().isEmpty()) {
            Set<Domain> domains = new HashSet<>();
            for (Long domainId : dto.getDomainIds()) {
                Domain domain = domainRepository.findById(domainId)
                        .orElseThrow(() -> new RuntimeException("Domaine non trouvé avec ID: " + domainId));
                domains.add(domain);
            }
            researcher.setDomains(domains);
        }

        // Associer un utilisateur existant (optionnel)
        if (dto.getUserId() != null) {
            User user = userRepository.findById(dto.getUserId())
                    .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé avec ID: " + dto.getUserId()));

            if (researcherRepository.existsByUserId(dto.getUserId())) {
                throw new RuntimeException("Cet utilisateur est déjà associé à un chercheur");
            }

            researcher.setUser(user);
        }

        return researcherRepository.save(researcher);
    }

    // CRUD - Read (All)
    @Transactional(readOnly = true)
    public List<Researcher> getAllResearchers() {
        log.info("Récupération de tous les chercheurs");
        return researcherRepository.findAll();
    }

    // CRUD - Read (By ID)
    @Transactional(readOnly = true)
    public Researcher getResearcherById(Long id) {
        log.info("Récupération du chercheur avec ID: {}", id);
        return researcherRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new RuntimeException("Chercheur non trouvé avec ID: " + id));
    }

    // CRUD - Update
    public Researcher updateResearcher(Long id, ResearcherRequestDTO dto) {
        log.info("Mise à jour du chercheur avec ID: {}", id);

        Researcher researcher = getResearcherById(id);

        researcher.setInstitution(dto.getInstitution());
        researcher.setPosition(dto.getPosition());
        researcher.setBio(dto.getBio());
        researcher.setPhotoUrl(dto.getPhotoUrl());
        researcher.setOrcidId(dto.getOrcidId());

        // Mettre à jour les domaines
        if (dto.getDomainIds() != null) {
            Set<Domain> domains = new HashSet<>();
            for (Long domainId : dto.getDomainIds()) {
                Domain domain = domainRepository.findById(domainId)
                        .orElseThrow(() -> new RuntimeException("Domaine non trouvé avec ID: " + domainId));
                domains.add(domain);
            }
            researcher.setDomains(domains);
        }

        return researcherRepository.save(researcher);
    }

    // CRUD - Delete
    public void deleteResearcher(Long id) {
        log.info("Suppression du chercheur avec ID: {}", id);

        Researcher researcher = getResearcherById(id);

        // Dissocier le chercheur des publications avant suppression
        researcher.getPublications().forEach(publication ->
                publication.getResearchers().remove(researcher));
        researcher.getPublications().clear();

        researcherRepository.delete(researcher);
        log.info("Chercheur supprimé avec succès: {}", id);
    }

    // Search
    @Transactional(readOnly = true)
    public List<Researcher> searchResearchers(String keyword) {
        log.info("Recherche de chercheurs avec mot-clé: {}", keyword);
        return researcherRepository.search(keyword);
    }

    // Find by domain
    @Transactional(readOnly = true)
    public List<Researcher> getResearchersByDomain(Long domainId) {
        log.info("Récupération des chercheurs du domaine ID: {}", domainId);
        return researcherRepository.findByDomainId(domainId);
    }
}