package com.project.webProject.dtos.response;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.Set;

@Data
@Builder
public class ProfileResponse {
    // Informations User
    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private String username;
    private Boolean enabled;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private RoleResponse role;

    // Informations Researcher (si existant)
    private ResearcherInfo researcher;

    @Data
    @Builder
    public static class RoleResponse {
        private Long id;
        private String name;
    }

    @Data
    @Builder
    public static class ResearcherInfo {
        private Long id;
        private String institution;
        private String position;
        private String bio;
        private String photoUrl;
        private String orcidId;
        private Set<DomainResponse> domains;

        @Data
        @Builder
        public static class DomainResponse {
            private Long id;
            private String name;
            private String description;
        }
    }
}
