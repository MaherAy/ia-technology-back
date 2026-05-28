package com.project.webProject.services;

import com.project.webProject.dtos.response.SectionDTO;
import com.project.webProject.entities.Section;
import com.project.webProject.repositories.SectionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SectionService {

    private final SectionRepository sectionRepository;

    // Récupérer toutes les sections (pour le panel modérateur)
    public List<SectionDTO> getAllSections() {
        return sectionRepository.findAll()
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    // Récupérer uniquement les sections affichées (pour la home)
    public List<SectionDTO> getDisplayedSections() {
        return sectionRepository.findByDisplayedTrueOrderByOrdreAsc()
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    // Mise à jour par le modérateur
    public List<SectionDTO> updateSections(List<SectionDTO> dtos) {
        List<Section> updated = dtos.stream().map(dto -> {
            Section section = sectionRepository.findById(dto.getId())
                    .orElseThrow(() -> new RuntimeException("Section non trouvée"));
            section.setDisplayed(dto.isDisplayed());
            section.setOrdre(dto.getOrdre());
            return section;
        }).collect(Collectors.toList());

        return sectionRepository.saveAll(updated)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
    // Créer une nouvelle section
    public SectionDTO createSection(SectionDTO dto) {
        if (sectionRepository.existsByLibelle(dto.getLibelle())) {
            throw new RuntimeException("Une section avec ce libelle existe déjà : " + dto.getLibelle());
        }
        if (sectionRepository.existsByOrdre(dto.getOrdre())) {
            throw new RuntimeException("Une section avec cet ordre existe déjà : " + dto.getOrdre());
        }

        Section section = new Section();
        section.setLibelle(dto.getLibelle());
        section.setDisplayed(dto.isDisplayed());
        section.setOrdre(dto.getOrdre());

        return toDTO(sectionRepository.save(section));
    }

    // Modifier une section existante par ID
    public SectionDTO updateSection(Long id, SectionDTO dto) {
        Section section = sectionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Section introuvable avec l'id : " + id));

        if (!section.getLibelle().equals(dto.getLibelle())) {
            if (sectionRepository.existsByLibelle(dto.getLibelle())) {
                throw new RuntimeException("Ce libelle est déjà utilisé : " + dto.getLibelle());
            }
            section.setLibelle(dto.getLibelle());
        }

        if (!(section.getOrdre() == dto.getOrdre())) {
            if (sectionRepository.existsByOrdre(dto.getOrdre())) {
                throw new RuntimeException("Cet ordre est déjà utilisé : " + dto.getOrdre());
            }
            section.setOrdre(dto.getOrdre());
        }

        section.setDisplayed(dto.isDisplayed());

        return toDTO(sectionRepository.save(section));
    }
    public void deleteSection(Long id) {
        Section section = sectionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Section introuvable avec l'id : " + id));
        sectionRepository.delete(section);
    }
    private SectionDTO toDTO(Section s) {
        SectionDTO dto = new SectionDTO();
        dto.setId(s.getId());
        dto.setLibelle(s.getLibelle());
        dto.setDisplayed(s.isDisplayed());
        dto.setOrdre(s.getOrdre());
        return dto;
    }
}