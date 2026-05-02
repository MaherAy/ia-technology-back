// services/AdminUserService.java (Gestion des comptes utilisateurs par l'admin)
package com.project.webProject.services;

import com.project.webProject.dtos.request.UserRequest;
import com.project.webProject.entities.Role;
import com.project.webProject.entities.User;
import com.project.webProject.enums.RoleName;
import com.project.webProject.repositories.RoleRepository;
import com.project.webProject.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class AdminUserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    // Créer un compte utilisateur
    public User createUser(UserRequest dto) {
        log.info("Création d'un nouvel utilisateur: {}", dto.getUsername());

        // Vérifier les doublons
        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new RuntimeException("Un utilisateur avec cet email existe déjà");
        }
        if (userRepository.existsByUsername(dto.getUsername())) {
            throw new RuntimeException("Un utilisateur avec ce nom d'utilisateur existe déjà");
        }

        // Récupérer le rôle
        RoleName roleName = dto.getRoleName() != null ? dto.getRoleName() : RoleName.ROLE_USER;
        Role role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new RuntimeException("Rôle non trouvé: " + roleName));

        // Créer l'utilisateur
        User user = User.builder()
                .firstName(dto.getFirstName())
                .lastName(dto.getLastName())
                .email(dto.getEmail())
                .username(dto.getUsername())
                .password(passwordEncoder.encode(dto.getPassword()))
                .enabled(dto.getEnabled() != null ? dto.getEnabled() : true)
                .role(role)
                .build();

        return userRepository.save(user);
    }

    // Récupérer tous les utilisateurs
    @Transactional(readOnly = true)
    public List<User> getAllUsers() {
        log.info("Récupération de tous les utilisateurs");
        return userRepository.findAll();
    }

    // Récupérer un utilisateur par ID
    @Transactional(readOnly = true)
    public User getUserById(Long id) {
        log.info("Récupération de l'utilisateur avec ID: {}", id);
        return userRepository.findByIdWithRole(id)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé avec ID: " + id));
    }

    // Mettre à jour le rôle d'un utilisateur
    public User updateUserRole(Long userId, RoleName newRoleName) {
        log.info("Mise à jour du rôle de l'utilisateur {} vers {}", userId, newRoleName);

        User user = getUserById(userId);
        Role newRole = roleRepository.findByName(newRoleName)
                .orElseThrow(() -> new RuntimeException("Rôle non trouvé: " + newRoleName));

        user.setRole(newRole);
        return userRepository.save(user);
    }

    // Activer/Désactiver un utilisateur
    public User toggleUserEnabled(Long userId, boolean enabled) {
        log.info("{} de l'utilisateur {}", enabled ? "Activation" : "Désactivation", userId);

        User user = getUserById(userId);
        user.setEnabled(enabled);

        return userRepository.save(user);
    }

    // Supprimer un utilisateur
    public void deleteUser(Long id) {
        log.info("Suppression de l'utilisateur avec ID: {}", id);

        User user = getUserById(id);

        // Vérifier si l'utilisateur est associé à un chercheur
        if (user.getResearcher() != null) {
            throw new RuntimeException("Impossible de supprimer cet utilisateur car il est associé à un chercheur");
        }

        userRepository.delete(user);
        log.info("Utilisateur supprimé avec succès: {}", id);
    }

    // Rechercher des utilisateurs par rôle
    @Transactional(readOnly = true)
    public List<User> getUsersByRole(RoleName roleName) {
        log.info("Récupération des utilisateurs avec le rôle: {}", roleName);
        return userRepository.findByRoleName(roleName);
    }

    // Mettre à jour partiellement un utilisateur (champs optionnels)
    public User updateUser(Long userId, com.project.webProject.dtos.request.UserUpdateRequest dto) {
        log.info("Mise à jour partielle de l'utilisateur {}", userId);

        User user = getUserById(userId);

        if (dto.getFirstName() != null) {
            user.setFirstName(dto.getFirstName());
        }
        if (dto.getLastName() != null) {
            user.setLastName(dto.getLastName());
        }
        if (dto.getEmail() != null) {
            user.setEmail(dto.getEmail());
        }
        if (dto.getUsername() != null) {
            user.setUsername(dto.getUsername());
        }
        if (dto.getPassword() != null && !dto.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(dto.getPassword()));
        }
        if (dto.getRoleName() != null) {
            Role newRole = roleRepository.findByName(dto.getRoleName())
                    .orElseThrow(() -> new RuntimeException("Rôle non trouvé: " + dto.getRoleName()));
            user.setRole(newRole);
        }
        if (dto.getEnabled() != null) {
            user.setEnabled(dto.getEnabled());
        }

        return userRepository.save(user);
    }
}