package com.project.webProject.dtos.response;

import com.project.webProject.enums.SectionType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @AllArgsConstructor @NoArgsConstructor
public class SectionDTO {
    private Long id;
    private SectionType libelle;
    private boolean displayed;
    private int ordre;
}