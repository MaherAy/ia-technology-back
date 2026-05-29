package com.project.webProject.controllers.secured;

import com.project.webProject.dtos.request.DomainRequest;
import com.project.webProject.dtos.response.ApiResponse;
import com.project.webProject.entities.Domain;
import com.project.webProject.services.DomainService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/domains")
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer Authentication")
@PreAuthorize("hasAnyRole('ADMIN','MODERATOR')")

public class DomainSecuredController {

    private final DomainService domainService;

    @PostMapping
    public ResponseEntity<ApiResponse<Domain>> createDomain(@RequestBody DomainRequest dto) {
        Domain created = domainService.createDomain(dto);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(created, "Domain created successfully"));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Domain>> updateDomain(
            @PathVariable Long id,
            @RequestBody DomainRequest dto) {
        Domain updated = domainService.updateDomain(id, dto);
        return ResponseEntity.ok(ApiResponse.success(updated, "Domain updated successfully"));
    }

    @PutMapping("/modify-display")
    public ResponseEntity<ApiResponse<String>> modifyDisplayDomains(
            @RequestBody List<Long> domainsIds
    ) {
        domainService.modifyDisplayDomains(domainsIds);
        return ResponseEntity.ok(ApiResponse.success("UPDATED SUCCESSFULLY","domains updated successfully"));
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteDomain(@PathVariable Long id) {
        domainService.deleteDomain(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Domain deleted successfully"));
    }


}