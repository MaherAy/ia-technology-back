package com.project.webProject.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.project.webProject.enums.RoleName;
import jakarta.persistence.*;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "roles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Role {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, unique = true, length = 30)
    private RoleName name;


    @OneToMany(mappedBy = "role")
    @JsonIgnore                               // Role n'a pas besoin d'exposer ses users
    private Set<User> users = new HashSet<>();
}