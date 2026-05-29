package com.project.webProject.services;

import com.project.webProject.entities.Interaction;
import com.project.webProject.entities.Publication;
import com.project.webProject.entities.User;
import com.project.webProject.enums.InteractionType;
import com.project.webProject.repositories.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.*;

import java.util.List;
import java.util.Map;

@Service
public class InteractionService {
    private final InteractionRepository interactionRepository;
    private final UserRepository userRepository;
    private final PublicationRepository publicationRepository;

    private final RestTemplate restTemplate = new RestTemplate();
    //private final String AI_SERVICE_URL = "http://localhost:8000";
    private final String AI_SERVICE_URL = "http://localhost:8001";


    public InteractionService(
            InteractionRepository interactionRepository,
            UserRepository userRepository,
            PublicationRepository publicationRepository
    ) {
        this.interactionRepository = interactionRepository;
        this.userRepository = userRepository;
        this.publicationRepository = publicationRepository;
    }

    public void recordInteraction(Long userId, Long publicationId, String type) {

        // 🔹 1. récupérer entités
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Publication publication = publicationRepository.findById(publicationId)
                .orElseThrow(() -> new RuntimeException("Publication not found"));

        // 🔹 2. créer interaction
        Interaction interaction = Interaction.builder()
                .user(user)
                .publication(publication)
                .type(InteractionType.valueOf(type.toUpperCase()))
                .build();


        interactionRepository.save(interaction);

        // 🔹 3. envoyer à FastAPI
        try {
            Map<String, Object> body = Map.of(
                    "user_id", userId,
                    "publication_id", publicationId,
                    "type", type
            );

            restTemplate.postForObject(
                    AI_SERVICE_URL + "/interactions",
                    body,
                    String.class
            );

        } catch (Exception e) {
            System.out.println("⚠️ AI service down: " + e.getMessage());
        }
    }
    public List<Interaction>  getAllInteractions(){
        return this.interactionRepository.findAll();
    }
}