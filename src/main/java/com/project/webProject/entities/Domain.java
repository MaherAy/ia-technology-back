package com.project.webProject.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "domains")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Domain {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    // Dans la classe Domain
    @ManyToMany(mappedBy = "domains")
    @JsonIgnoreProperties({"domains", "publications", "user"})   // Researcher sans retour
    private Set<Researcher> researchers = new HashSet<>();

    @OneToMany(mappedBy = "domain", fetch = FetchType.LAZY)
    @JsonIgnoreProperties({"domain", "researchers", "interactions"})  // Publication sans retour
    @Builder.Default
    private Set<Publication> publications = new HashSet<>();

    private boolean displayed=false;

}