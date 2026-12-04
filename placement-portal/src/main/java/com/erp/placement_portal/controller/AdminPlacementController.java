package com.erp.placement_portal.controller;

import com.erp.placement_portal.dto.AdminApplicationDto;
import com.erp.placement_portal.dto.AdminOfferDto;
import com.erp.placement_portal.dto.ApplicationDecisionRequest;
import com.erp.placement_portal.service.AdminPlacementService;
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
public class AdminPlacementController {

    private final AdminPlacementService adminPlacementService;

    @GetMapping("/offers")
    public List<AdminOfferDto> getAllOffers() {
        return adminPlacementService.getAllOffers();
    }

    @GetMapping("/applications")
    public List<AdminApplicationDto> getAllApplications() {
        return adminPlacementService.getAllApplications();
    }

    @PatchMapping("/applications/{applicationId}")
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
