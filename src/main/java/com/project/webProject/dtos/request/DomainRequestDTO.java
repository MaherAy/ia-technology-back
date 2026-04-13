// dto/request/DomainRequestDTO.java
package com.project.webProject.dtos.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class DomainRequestDTO {

    @NotBlank(message = "Le nom du domaine est obligatoire")
    @Size(max = 100, message = "Le nom ne peut pas dépasser 100 caractères")
    private String name;

    @Size(max = 65535, message = "La description est trop longue")
    private String description;
}