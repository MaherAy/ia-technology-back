package com.project.webProject.dtos.request;

import lombok.Getter;
import lombok.Setter;
@Getter
@Setter
public class InteractionRequest {

    private Long userId;
    private Long publicationId;
    private String type; // VIEW / CLICK / DOWNLOAD


}