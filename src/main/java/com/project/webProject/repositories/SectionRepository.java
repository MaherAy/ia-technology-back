package com.project.webProject.repositories;

import com.project.webProject.entities.Section;
import com.project.webProject.enums.SectionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SectionRepository extends JpaRepository<Section, Long> {
    List<Section> findByDisplayedTrueOrderByOrdreAsc();
    Optional<Section> findByLibelle(SectionType libelle); // à ajouter
    boolean existsByLibelle(SectionType libelle);
    boolean existsByOrdre(Integer ordre);
}