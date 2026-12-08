package com.erp.placement_portal.controller;

import com.erp.placement_portal.dto.AdminApplicationDto;
import com.erp.placement_portal.dto.AdminOfferDto;
import com.erp.placement_portal.dto.ApplicationDecisionRequest;
import com.erp.placement_portal.service.AdminPlacementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@Tag(name = "Admin Placement", description = "Admin review of all offers and student applications")
public class AdminPlacementController {

    private final AdminPlacementService adminPlacementService;

    @GetMapping("/offers")
    @Operation(summary = "List all placement offers with application counts")
    public List<AdminOfferDto> getAllOffers() {
        return adminPlacementService.getAllOffers();
    }

    @GetMapping("/applications")
    @Operation(summary = "List all submitted student applications")
    public List<AdminApplicationDto> getAllApplications() {
        return adminPlacementService.getAllApplications();
    }

    @PatchMapping("/applications/{applicationId}")
    @Operation(summary = "Update selection decision and comments for an application")
    public AdminApplicationDto updateDecision(
        @PathVariable Integer applicationId,
        @Valid @RequestBody ApplicationDecisionRequest request
    ) {
        return adminPlacementService.updateDecision(applicationId, request);
    }

    @GetMapping("/applications/{applicationId}/cv")
    public ResponseEntity<Resource> downloadApplicantCv(@PathVariable Integer applicationId) {
        Resource resource = adminPlacementService.downloadApplicantCv(applicationId);
        return ResponseEntity.ok()
            .contentType(MediaType.APPLICATION_PDF)
            .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + resource.getFilename() + "\"")
            .body(resource);
    }
}
