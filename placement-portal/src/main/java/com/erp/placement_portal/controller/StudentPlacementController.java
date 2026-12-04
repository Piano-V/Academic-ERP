package com.erp.placement_portal.controller;

import com.erp.placement_portal.dto.PlacementOfferDto;
import com.erp.placement_portal.dto.StudentApplicationDto;
import com.erp.placement_portal.dto.StudentProfileDto;
import com.erp.placement_portal.service.StudentPlacementService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/student")
@RequiredArgsConstructor
public class StudentPlacementController {

    private final StudentPlacementService studentPlacementService;

    @GetMapping("/profile")
    public StudentProfileDto getProfile(Authentication authentication) {
        return studentPlacementService.getStudentProfile(authentication.getName());
    }

    @GetMapping("/offers")
    public List<PlacementOfferDto> getEligibleOffers(Authentication authentication) {
        return studentPlacementService.getEligibleOffers(authentication.getName());
    }

    @PostMapping(value = "/offers/{placementId}/apply", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<StudentApplicationDto> applyToOffer(
        Authentication authentication,
        @PathVariable Integer placementId,
        @RequestParam("cv") MultipartFile cv,
        @RequestParam(value = "about", required = false) String about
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
}
