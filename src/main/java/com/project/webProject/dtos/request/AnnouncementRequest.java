package com.project.webProject.dtos.request;

import lombok.Data;

@Data
public class AnnouncementRequest {
    private String title;
    private String content;
    private boolean pinned;
}