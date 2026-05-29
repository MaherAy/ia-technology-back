package com.project.webProject.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.project.webProject.enums.InteractionType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "interactions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Interaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonIgnoreProperties({"interactions", "researcher"})     // User sans interactions
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "publication_id", nullable = false)
    @JsonIgnoreProperties({"interactions", "researchers"})    // Publication sans interactions
    private Publication publication;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private InteractionType type;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;
}