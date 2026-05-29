// services/DomainService.java
package com.project.webProject.services;

import com.project.webProject.dtos.request.DomainRequest;
import com.project.webProject.entities.Announcement;
import com.project.webProject.entities.Domain;
import com.project.webProject.entities.Researcher;
import com.project.webProject.repositories.DomainRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class DomainService {

    private final DomainRepository domainRepository;

    // CRUD - Create
    public Domain createDomain(DomainRequest dto) {
        log.info("Création d'un nouveau domaine: {}", dto.getName());

        if (domainRepository.existsByName(dto.getName())) {
            throw new RuntimeException("Un domaine avec ce nom existe déjà");
        }

        Domain domain = Domain.builder()
                .name(dto.getName())
                .description(dto.getDescription())
                .build();

        return domainRepository.save(domain);
    }

    // CRUD - Read (All)
    @Transactional(readOnly = true)
    public List<Domain> getAllDomains() {
        log.info("Récupération de tous les domaines");
        return domainRepository.findAll(Sort.by(Sort.Direction.DESC, "id"));
    }

    // CRUD - Read (By ID)
    @Transactional(readOnly = true)
    public Domain getDomainById(Long id) {
        log.info("Récupération du domaine avec ID: {}", id);
        return domainRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new RuntimeException("Domaine non trouvé avec ID: " + id));
    }

    public List<Domain> displayedDomains() {
        return domainRepository.findByDisplayedTrue();
    }

    public void modifyDisplayDomains(List<Long> domainIds) {

        List<Domain> allDomains = domainRepository.findAll();

        allDomains.forEach(domain ->
                domain.setDisplayed(
                        domainIds.contains(domain.getId())
                )
        );

        domainRepository.saveAll(allDomains);
    }
    // CRUD - Update
    public Domain updateDomain(Long id, DomainRequest dto) {
        log.info("Mise à jour du domaine avec ID: {}", id);

        Domain domain = getDomainById(id);

        // Vérifier si le nouveau nom n'est pas déjà utilisé par un autre domaine
        if (!domain.getName().equals(dto.getName()) &&
                domainRepository.existsByName(dto.getName())) {
            throw new RuntimeException("Un domaine avec ce nom existe déjà");
        }

        domain.setName(dto.getName());
        domain.setDescription(dto.getDescription());

        return domainRepository.save(domain);
    }

    // CRUD - Delete
    public void deleteDomain(Long id) {
        log.info("Suppression du domaine avec ID: {}", id);

        Domain domain = getDomainById(id);

        // Vérifier si le domaine a des publications ou chercheurs associés
        if (!domain.getPublications().isEmpty()) {
            throw new RuntimeException("Impossible de supprimer ce domaine car il contient des publications");
        }

        domainRepository.delete(domain);
        log.info("Domaine supprimé avec succès: {}", id);
    }

    // Search
    @Transactional(readOnly = true)
    public List<Domain> searchDomains(String keyword) {
        log.info("Recherche de domaines avec mot-clé: {}", keyword);
        List<Domain> domains = domainRepository.searchByName(keyword);
        domains.sort((a, b) -> Long.compare(b.getId(), a.getId()));
        return domains;
    }
}