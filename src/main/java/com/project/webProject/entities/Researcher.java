package com.project.webProject.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "researchers")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Researcher {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 100)
    private String institution;

    @Column(length = 100)
    private String position;

    @Column(columnDefinition = "TEXT")
    private String bio;

    @Column(length = 255)
    private String photoUrl;

    @Column(length = 100)
    private String orcidId;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    // ManyToMany avec Domain (un chercheur peut appartenir à plusieurs domaines)
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "researcher_domains",
            joinColumns       = @JoinColumn(name = "researcher_id"),
            inverseJoinColumns = @JoinColumn(name = "domain_id")
    )
    @JsonIgnoreProperties({"researchers", "publications"})   // Domain sans retour
    private Set<Domain> domains = new HashSet<>();

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", unique = true)
    @JsonIgnoreProperties({"researcher", "interactions"})    // User sans retour researcher
    private User user;

    @ManyToMany(mappedBy = "researchers")
    @JsonIgnoreProperties({"researchers", "interactions"})   // Publication sans researchers
    @Builder.Default
    private Set<Publication> publications = new HashSet<>();

    private boolean displayed=false;

}