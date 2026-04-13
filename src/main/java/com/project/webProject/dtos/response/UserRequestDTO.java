// dto/request/UserAccountRequestDTO.java
package com.project.webProject.dtos.response;

import com.project.webProject.enums.RoleName;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UserRequestDTO {

    @NotBlank(message = "Le prénom est obligatoire")
    @Size(max = 50)
    private String firstName;

    @NotBlank(message = "Le nom est obligatoire")
    @Size(max = 50)
    private String lastName;

    @NotBlank(message = "L'email est obligatoire")
    @Email(message = "Email invalide")
    @Size(max = 80)
    private String email;

    @NotBlank(message = "Le nom d'utilisateur est obligatoire")
    @Size(max = 50)
    private String username;

    @NotBlank(message = "Le mot de passe est obligatoire")
    @Size(min = 6, message = "Le mot de passe doit contenir au moins 6 caractères")
    private String password;

    private RoleName roleName;  // ADMIN, MODERATOR, USER

    private Boolean enabled = true;
}