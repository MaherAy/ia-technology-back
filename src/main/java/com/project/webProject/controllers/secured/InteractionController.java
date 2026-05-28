package com.project.webProject.controllers.secured;

import com.project.webProject.dtos.request.InteractionRequest;
import com.project.webProject.dtos.response.ApiResponse;
import com.project.webProject.entities.Interaction;
import com.project.webProject.entities.Publication;
import com.project.webProject.services.InteractionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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

    @GetMapping
    public ResponseEntity<ApiResponse<List<Interaction>>> getAllInteractions() {
        List<Interaction> interactions = this.interactionService.getAllInteractions();
        return ResponseEntity.ok(ApiResponse.success(interactions, "Publications retrieved successfully"));
    }
}