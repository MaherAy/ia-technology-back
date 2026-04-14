package com.project.webProject.controllers;

import com.project.webProject.dtos.request.LoginRequest;
import com.project.webProject.dtos.request.RegisterRequest;
import com.project.webProject.dtos.response.ApiResponse;
import com.project.webProject.dtos.response.JwtResponse;
import com.project.webProject.dtos.response.RegisterResponse;
import com.project.webProject.entities.User;
import com.project.webProject.services.AuthService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication")
@Slf4j
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<JwtResponse>> login(@Valid @RequestBody LoginRequest request) {
        JwtResponse jwtResponse = authService.loginUser(request);
        return ResponseEntity.ok(ApiResponse.success(jwtResponse, "Login successful"));
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<RegisterResponse>> register(@Valid @RequestBody RegisterRequest request) {
        User savedUser = authService.registerUser(request);
        RegisterResponse userResponse = authService.buildUserResponse(savedUser);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(userResponse, "User registered successfully"));
    }
}