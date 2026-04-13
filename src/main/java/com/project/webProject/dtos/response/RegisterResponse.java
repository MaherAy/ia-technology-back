package com.project.webProject.dtos.response;

import com.project.webProject.entities.Role;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class RegisterResponse {
    private String firstName;
    private String lastName;
    private String username;
    private String email;
    private Long id;
    private boolean enabled;
    private String role;
}
