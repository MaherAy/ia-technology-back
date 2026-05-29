// src/main/java/com/project/webProject/services/RecommendationService.java
package com.project.webProject.services;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.ResourceAccessException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Map;

@Service
public class RecommendationService {

    private final RestTemplate restTemplate = new RestTemplate();
    // private final String AI_URL = "http://localhost:8000";
    private final String AI_URL = "http://localhost:8001";

    public Object getRecommendations(Long userId) {
        try {
            return restTemplate.getForObject(
                    AI_URL + "/recommend/" + userId + "?top_n=2",
                    Object.class
            );
        } catch (Exception e) {
            return Map.of(
                    "error", "AI service unavailable",
                    "recommendations", List.of()
            );
        }
    }
}