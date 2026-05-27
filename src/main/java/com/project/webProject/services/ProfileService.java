package com.project.webProject.services;

import com.project.webProject.dtos.request.ChangePasswordRequest;
import com.project.webProject.dtos.request.ProfileUpdateRequest;
import com.project.webProject.dtos.response.ProfileResponse;
import com.project.webProject.entities.Domain;
import com.project.webProject.entities.Researcher;
import com.project.webProject.entities.User;
import com.project.webProject.exceptions.UserNotFoundException;
import com.project.webProject.repositories.DomainRepository;
import com.project.webProject.repositories.ResearcherRepository;
import com.project.webProject.repositories.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProfileService {

    private final UserRepository userRepository;
    private final ResearcherRepository researcherRepository;
    private final DomainRepository domainRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public ProfileResponse updateProfile(ProfileUpdateRequest request) {
        // Récupérer l'utilisateur connecté
        User currentUser = getCurrentUser();

        // Mettre à jour uniquement les champs autorisés
        currentUser.setFirstName(request.getFirstName());
        currentUser.setLastName(request.getLastName());
        // Ne pas modifier: id, email, username, enabled, password

        User updatedUser = userRepository.save(currentUser);

        // Si l'utilisateur a un rôle RESEARCHER, mettre à jour ses informations
        if (isResearcher(currentUser)) {
            updateResearcherInfo(currentUser, request);
        }

        return buildProfileResponse(updatedUser);
    }

    @Transactional
    public ProfileResponse getMyProfile() {
        User currentUser = getCurrentUser();
        return buildProfileResponse(currentUser);
    }

    private void updateResearcherInfo(User user, ProfileUpdateRequest request) {
        Researcher researcher = user.getResearcher();

        if (researcher == null) {
            // Créer un nouveau profil chercheur si nécessaire
            researcher = Researcher.builder()
                    .user(user)
                    .build();
        }

        // Mettre à jour les champs du chercheur
        if (request.getInstitution() != null) {
            researcher.setInstitution(request.getInstitution());
        }
        if (request.getPosition() != null) {
            researcher.setPosition(request.getPosition());
        }
        if (request.getBio() != null) {
            researcher.setBio(request.getBio());
        }
        if (request.getOrcidId() != null) {
            researcher.setOrcidId(request.getOrcidId());
        }

        // Mettre à jour les domaines de recherche
        if (request.getDomainIds() != null && !request.getDomainIds().isEmpty()) {
            Set<Domain> domains = new HashSet<>(domainRepository.findAllById(request.getDomainIds()));
            researcher.setDomains(domains);
        }

        researcherRepository.save(researcher);
    }

    private User getCurrentUser() {
        UserDetails userDetails = (UserDetails) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();

        String username = userDetails.getUsername();
        return userRepository.findByUsernameOrEmail(username, username)
                .orElseThrow(() -> new UserNotFoundException("User not found"));
    }

    private boolean isResearcher(User user) {
        return user.getRole() != null &&
                user.getRole().getName().toString().equals("ROLE_RESEARCHER");
    }

    private ProfileResponse buildProfileResponse(User user) {
        ProfileResponse.ProfileResponseBuilder responseBuilder = ProfileResponse.builder()
                .id(user.getId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .username(user.getUsername())
                .enabled(user.getEnabled())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .role(ProfileResponse.RoleResponse.builder()
                        .id(user.getRole().getId())
                        .name(user.getRole().getName().toString())
                        .build());

        // Ajouter les informations chercheur si disponibles
        if (user.getResearcher() != null) {
            Researcher researcher = user.getResearcher();

            Set<ProfileResponse.ResearcherInfo.DomainResponse> domainResponses = null;
            if (researcher.getDomains() != null) {
                domainResponses = researcher.getDomains().stream()
                        .map(domain -> ProfileResponse.ResearcherInfo.DomainResponse.builder()
                                .id(domain.getId())
                                .name(domain.getName())
                                .description(domain.getDescription())
                                .build())
                        .collect(Collectors.toSet());
            }

            ProfileResponse.ResearcherInfo researcherInfo = ProfileResponse.ResearcherInfo.builder()
                    .id(researcher.getId())
                    .institution(researcher.getInstitution())
                    .position(researcher.getPosition())
                    .bio(researcher.getBio())
                    .photoUrl(researcher.getPhotoUrl())
                    .orcidId(researcher.getOrcidId())
                    .domains(domainResponses)
                    .build();

            responseBuilder.researcher(researcherInfo);
        }

        return responseBuilder.build();
    }
    public String changePassword( ChangePasswordRequest request) {

        User currentUser = getCurrentUser();

        if (!passwordEncoder.matches(request.getOldPassword(), currentUser.getPassword())) {
            throw new BadCredentialsException("Ancien mot de passe incorrect");
        }

        if (passwordEncoder.matches(request.getNewPassword(), currentUser.getPassword())) {
            throw new IllegalArgumentException("Le nouveau mot de passe doit être différent de l'ancien");
        }

        currentUser.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(currentUser);
        return "Mot de passe modifié avec succés";
    }
}