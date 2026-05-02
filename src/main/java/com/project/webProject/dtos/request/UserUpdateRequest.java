package com.project.webProject.dtos.request;

import com.project.webProject.enums.RoleName;
import lombok.Data;

@Data
public class UserUpdateRequest {
    private String firstName;
    private String lastName;
    private String email;
    private String username;
    private String password;
    private RoleName roleName;
    private Boolean enabled;
}
