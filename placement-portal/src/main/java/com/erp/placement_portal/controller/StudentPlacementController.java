package com.erp.placement_portal.controller;

import com.erp.placement_portal.dto.PlacementOfferDto;
import com.erp.placement_portal.dto.StudentApplicationDto;
import com.erp.placement_portal.dto.StudentProfileDto;
import com.erp.placement_portal.service.StudentPlacementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/student")
@RequiredArgsConstructor
@Tag(name = "Student Placement", description = "Student profile, eligible offers, CV upload, and applications")
public class StudentPlacementController {

    private final StudentPlacementService studentPlacementService;

    @GetMapping("/profile")
    @Operation(summary = "Get student profile and dynamically computed CGPA")
    public StudentProfileDto getProfile(Authentication authentication) {
        return studentPlacementService.getStudentProfile(authentication.getName());
    }

    @GetMapping("/offers")
    @Operation(summary = "List placement offers eligible for the signed-in student")
    public List<PlacementOfferDto> getEligibleOffers(Authentication authentication) {
        return studentPlacementService.getEligibleOffers(authentication.getName());
    }

    @PostMapping(value = "/offers/{placementId}/apply", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Apply to an eligible placement offer with a PDF CV")
    public ResponseEntity<StudentApplicationDto> applyToOffer(
        Authentication authentication,
        @PathVariable Integer placementId,
        @RequestPart("cv") MultipartFile cv,
        @RequestPart(value = "about", required = false) String about
    ) {
        StudentApplicationDto created = studentPlacementService.applyToOffer(
            authentication.getName(),
            placementId,
            cv,
            about
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/applications")
    public List<StudentApplicationDto> getMyApplications(Authentication authentication) {
        return studentPlacementService.getMyApplications(authentication.getName());
    }

    @GetMapping("/applications/{applicationId}/cv")
    public ResponseEntity<Resource> downloadOwnCv(
        Authentication authentication,
        @PathVariable Integer applicationId
    ) {
        Resource resource = studentPlacementService.downloadOwnCv(authentication.getName(), applicationId);
        return ResponseEntity.ok()
            .contentType(MediaType.APPLICATION_PDF)
            .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + resource.getFilename() + "\"")
            .body(resource);
    }

    @DeleteMapping("/applications/{applicationId}")
    @Operation(summary = "Withdraw a pending application")
    public ResponseEntity<Void> withdrawApplication(
        Authentication authentication,
        @PathVariable Integer applicationId
    ) {
        studentPlacementService.withdrawPendingApplication(authentication.getName(), applicationId);
        return ResponseEntity.noContent().build();
    }
}
