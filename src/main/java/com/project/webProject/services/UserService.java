// services/UserService.java
package com.project.webProject.services;

import com.project.webProject.dtos.request.UserRequest;
import com.project.webProject.entities.Role;
import com.project.webProject.entities.User;
import com.project.webProject.enums.RoleName;
import com.project.webProject.repositories.RoleRepository;
import com.project.webProject.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final ResearcherService researcherService;

    public User create(UserRequest dto) {
        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new RuntimeException("Un utilisateur avec cet email existe déjà");
        }
        if (userRepository.existsByUsername(dto.getUsername())) {
            throw new RuntimeException("Un utilisateur avec ce nom d'utilisateur existe déjà");
        }
        if (userRepository.existsByEmail(dto.getUsername())) {
            throw new RuntimeException("Le nom d'utilisateur est déjà utilisé comme email");
        }
        if (userRepository.existsByUsername(dto.getEmail())) {
            throw new RuntimeException("L'email est déjà utilisé comme nom d'utilisateur");
        }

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

    public List<User> findAll() {
        return userRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt", "id"));
    }

    public User findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
    }

    @Transactional
    public void delete(Long id) {
        User user = findById(id);

        if (user.getResearcher() != null) {
            researcherService.deleteResearcher(user.getResearcher().getId());
        }

        user.setResearcher(null);
        userRepository.delete(user);
    }

    public User findByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé avec username: " + username));
    }

    public User findByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé avec email: " + email));
    }
}