package com.project.webProject.entities;

import com.project.webProject.enums.SectionType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "section")
@Getter
@Setter
public class Section {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, unique = true)
    private SectionType libelle;

    private boolean displayed;

    private int ordre;

    // getters / setters
}
