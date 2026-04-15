package com.project.webProject.controllers;

import com.project.webProject.dtos.request.InteractionRequest;
import com.project.webProject.services.InteractionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/interactions")
public class InteractionController {

    private final InteractionService interactionService;

    public InteractionController(InteractionService interactionService) {
        this.interactionService = interactionService;
    }


    @PostMapping
    public ResponseEntity<String> record(@RequestBody   InteractionRequest request) {

        interactionService.recordInteraction(
                request.getUserId(),
                request.getPublicationId(),
                request.getType()
        );

        return ResponseEntity.ok("recorded");
    }
}