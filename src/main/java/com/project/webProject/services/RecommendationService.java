package com.project.webProject.services;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class RecommendationService {

    private final RestTemplate restTemplate = new RestTemplate();

    public String getRecommendations(Long userId) {
        String url = "http://localhost:8000/recommend/" + userId;
        return restTemplate.getForObject(url, String.class);
    }
}