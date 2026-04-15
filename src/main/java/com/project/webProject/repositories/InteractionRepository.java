package com.project.webProject.repositories;

import com.project.webProject.entities.Interaction;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InteractionRepository extends JpaRepository<Interaction, Long> {}