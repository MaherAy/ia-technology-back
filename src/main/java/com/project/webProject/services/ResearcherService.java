// services/ResearcherService.java
package com.project.webProject.services;

import com.project.webProject.dtos.request.ResearcherRequest;
import com.project.webProject.dtos.request.UserRequest;
import com.project.webProject.entities.*;
import com.project.webProject.enums.RoleName;
import com.project.webProject.repositories.DomainRepository;
import com.project.webProject.repositories.ResearcherRepository;
import com.project.webProject.repositories.RoleRepository;
import com.project.webProject.repositories.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ResearcherService {

    private final ResearcherRepository researcherRepository;
    private final RoleRepository roleRepository;
    private final DomainRepository domainRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;


    // CRUD - Create
    public Researcher createResearcher(ResearcherRequest dto) {
        log.info("Création d'un nouveau chercheur");
        User createdUser = this.createUser(dto.getUser());
        Researcher researcher = Researcher.builder()
                .institution(dto.getInstitution())
                .position(dto.getPosition())
                .bio(dto.getBio())
                .photoUrl(dto.getPhotoUrl())
                .orcidId(dto.getOrcidId())
                .user(createdUser)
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

    public List<Researcher> displayedResearchers() {
        return researcherRepository.findByDisplayedTrue(
                Sort.by(Sort.Direction.DESC, "createdAt", "id")
        );
    }

    public void modifyDisplayResearchers(List<Long> researchersIds) {

        List<Researcher> allResearchers = researcherRepository.findAll();

        allResearchers.forEach(researcher ->
                researcher.setDisplayed(
                        researchersIds.contains(researcher.getId())
                )
        );

        researcherRepository.saveAll(allResearchers);
    }
    // CRUD - Read (All)
    @Transactional(readOnly = true)
    public List<Researcher> getAllResearchers() {
        log.info("Récupération de tous les chercheurs");
        return researcherRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt", "id"));
    }

    // CRUD - Read (By ID)
    @Transactional(readOnly = true)
    public Researcher getResearcherById(Long id) {
        log.info("Récupération du chercheur avec ID: {}", id);
        return researcherRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new RuntimeException("Chercheur non trouvé avec ID: " + id));
    }

    // CRUD - Update
    public Researcher updateResearcher(Long id, ResearcherRequest dto) {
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
        User linkedUser = researcher.getUser();

        if (linkedUser != null && linkedUser.getResearcher() == researcher) {
            linkedUser.setResearcher(null);
        }

        researcher.setUser(null);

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
        List<Researcher> researchers = researcherRepository.search(keyword);
        researchers.sort((a, b) -> {
            if (a.getCreatedAt() == null && b.getCreatedAt() == null) return Long.compare(b.getId(), a.getId());
            if (a.getCreatedAt() == null) return 1;
            if (b.getCreatedAt() == null) return -1;
            return b.getCreatedAt().compareTo(a.getCreatedAt());
        });
        return researchers;
    }

    // Find by domain
    @Transactional(readOnly = true)
    public List<Researcher> getResearchersByDomain(String name) {
        log.info("Récupération des chercheurs du domaine: {}", name);
        List<Researcher> researchers = researcherRepository.findByDomain(name);
        researchers.sort((a, b) -> {
            if (a.getCreatedAt() == null && b.getCreatedAt() == null) return Long.compare(b.getId(), a.getId());
            if (a.getCreatedAt() == null) return 1;
            if (b.getCreatedAt() == null) return -1;
            return b.getCreatedAt().compareTo(a.getCreatedAt());
        });
        return researchers;
    }


    @Transactional
    public Researcher uploadPhoto(Long id, MultipartFile file) {
        Researcher researcher = researcherRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Researcher not found with id: " + id));

        try {
            // Créer le dossier uploads s'il n'existe pas
            String uploadDir = "uploads/researchers/";
            Files.createDirectories(Paths.get(uploadDir));

            // Générer un nom unique pour éviter les collisions
            String filename = UUID.randomUUID() + "_" + file.getOriginalFilename();
            Path filePath = Paths.get(uploadDir + filename);
            Files.write(filePath, file.getBytes());

            researcher.setPhotoUrl("/uploads/researchers/" + filename);
            return researcherRepository.save(researcher);

        } catch (IOException e) {
            throw new RuntimeException("Échec de l'upload de la photo", e);
        }
    }
    public User createUser(UserRequest dto) {
        User user = new User();
        user.setFirstName(dto.getFirstName());
        user.setLastName(dto.getLastName());
        user.setEmail(dto.getEmail());
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));

        RoleName roleName = dto.getRoleName() != null ? dto.getRoleName() : RoleName.ROLE_USER;
        Role role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new RuntimeException("Rôle non trouvé"));
        user.setRole(role);
        user.setEnabled(dto.getEnabled());

        return userRepository.save(user);
    }
}