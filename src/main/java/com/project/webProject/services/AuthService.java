package com.project.webProject.services;

import com.project.webProject.dtos.request.LoginRequest;
import com.project.webProject.dtos.request.RegisterRequest;
import com.project.webProject.dtos.response.JwtResponse;
import com.project.webProject.dtos.response.RegisterResponse;
import com.project.webProject.entities.Role;
import com.project.webProject.entities.User;
import com.project.webProject.enums.RoleName;
import com.project.webProject.exceptions.UserNotFoundException;
import com.project.webProject.repositories.RoleRepository;
import com.project.webProject.repositories.UserRepository;
import com.project.webProject.security.JwtTokenProvider;
import com.project.webProject.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;

    @Transactional
    public User registerUser(RegisterRequest request) {
        // Check if username already exists
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Username '" + request.getUsername() + "' is already taken");
        }

        // Block cross-field collisions (username == existing email)
        if (userRepository.existsByEmail(request.getUsername())) {
            throw new RuntimeException("Username '" + request.getUsername() + "' conflicts with an existing email");
        }

        // Check if email already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email '" + request.getEmail() + "' is already in use");
        }

        // Block cross-field collisions (email == existing username)
        if (userRepository.existsByUsername(request.getEmail())) {
            throw new RuntimeException("Email '" + request.getEmail() + "' conflicts with an existing username");
        }

        // Get default role
        Role role = roleRepository.findByName(RoleName.ROLE_USER)
                .orElseThrow(() -> new RuntimeException("Default role not found"));

        // Create new user
        User user = User.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(role)
                .build();

        User savedUser = userRepository.save(user);
        log.info("New user registered: {} with email: {}", savedUser.getUsername(), savedUser.getEmail());

        return savedUser;
    }

    public JwtResponse loginUser(LoginRequest request) {
        // Vérifier d'abord si l'utilisateur existe
        User user = resolveLoginIdentifier(request.getUsernameOrEmail());

        // Si l'utilisateur n'existe pas
        if (user == null) {
            log.error("User not found with username/email: {}", request.getUsernameOrEmail());
            throw new UserNotFoundException("User does not exist with username/email: " + request.getUsernameOrEmail());
        }

        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getUsernameOrEmail(), request.getPassword()
                    )
            );

            SecurityContextHolder.getContext().setAuthentication(authentication);

            UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();

            String accessToken = tokenProvider.generateToken(userPrincipal);
            String refreshToken = tokenProvider.generateRefreshToken(userPrincipal);

            return new JwtResponse(
                    accessToken, refreshToken, "Bearer",
                    userPrincipal.getId(),
                    userPrincipal.getUsername(),
                    userPrincipal.getEmail(),
                    userPrincipal.getAuthorities().iterator().next().getAuthority()
            );

        } catch (BadCredentialsException e) {
            log.error("Invalid password for user: {}", request.getUsernameOrEmail());
            throw new BadCredentialsException("Invalid password");
        } catch (AuthenticationException e) {
            log.error("Authentication failed for user: {}", request.getUsernameOrEmail(), e);
            throw new AuthenticationException("Authentication failed: " + e.getMessage()) {};
        }
    }

    public RegisterResponse buildUserResponse(User user) {
        return RegisterResponse.builder()
                .id(user.getId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .username(user.getUsername())
                .role(String.valueOf(user.getRole().getName()))
                .enabled(user.getEnabled())
                .build();
    }

    private User resolveLoginIdentifier(String usernameOrEmail) {
        var byUsername = userRepository.findByUsername(usernameOrEmail);
        var byEmail = userRepository.findByEmail(usernameOrEmail);

        if (byUsername.isPresent() && byEmail.isPresent()
                && !byUsername.get().getId().equals(byEmail.get().getId())) {
            throw new RuntimeException("Ambiguous login identifier: it matches one username and another user's email");
        }

        return byUsername.or(() -> byEmail).orElse(null);
    }
}