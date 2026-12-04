package com.erp.placement_portal.service;

import com.erp.placement_portal.dto.AdminApplicationDto;
import com.erp.placement_portal.dto.AdminOfferDto;
import com.erp.placement_portal.dto.ApplicationDecisionRequest;
import com.erp.placement_portal.entity.Placement;
import com.erp.placement_portal.entity.PlacementFilter;
import com.erp.placement_portal.entity.PlacementStudent;
import com.erp.placement_portal.entity.Student;
import com.erp.placement_portal.exception.ConflictException;
import com.erp.placement_portal.exception.ResourceNotFoundException;
import com.erp.placement_portal.repository.PlacementFilterRepository;
import com.erp.placement_portal.repository.PlacementRepository;
import com.erp.placement_portal.repository.PlacementStudentRepository;
import com.erp.placement_portal.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminPlacementService {

    private final PlacementRepository placementRepository;
    private final PlacementFilterRepository placementFilterRepository;
    private final PlacementStudentRepository placementStudentRepository;
    private final StudentRepository studentRepository;
    private final CvStorageService cvStorageService;

    @Transactional(readOnly = true)
    public List<AdminOfferDto> getAllOffers() {
        List<Placement> offers = placementRepository.findAllWithOrganisation();
        if (offers.isEmpty()) {
            return List.of();
        }

        List<Integer> offerIds = offers.stream().map(Placement::getId).toList();
        Map<Integer, List<PlacementFilter>> filtersByOffer = placementFilterRepository.findByPlacementIds(offerIds)
            .stream()
            .collect(Collectors.groupingBy(pf -> pf.getPlacement().getId()));

        List<PlacementStudent> allApplications = placementStudentRepository.findAllWithDetails();
        Map<Integer, List<PlacementStudent>> appsByOffer = allApplications.stream()
            .collect(Collectors.groupingBy(ps -> ps.getPlacement().getId()));

        return offers.stream().map(offer -> {
            List<PlacementFilter> filters = filtersByOffer.getOrDefault(offer.getId(), List.of());
            List<PlacementStudent> offerApps = appsByOffer.getOrDefault(offer.getId(), List.of());
            long acceptedCount = offerApps.stream().filter(a -> Boolean.TRUE.equals(a.getAcceptance())).count();
            return new AdminOfferDto(
                offer.getId(),
                offer.getOrganisation().getName(),
                offer.getProfile(),
                offer.getIntake(),
                offerApps.size(),
                acceptedCount,
                offer.getMinimumGrade(),
                PlacementEligibilityHelper.domainLabels(filters),
                PlacementEligibilityHelper.specialisationLabels(filters)
            );
        }).toList();
    }

    @Transactional(readOnly = true)
    public List<AdminApplicationDto> getAllApplications() {
        return placementStudentRepository.findAllWithDetails().stream()
            .map(this::toAdminApplicationDto)
            .toList();
    }

    @Transactional
    public AdminApplicationDto updateDecision(Integer applicationId, ApplicationDecisionRequest request) {
        PlacementStudent application = placementStudentRepository.findByIdWithStudentAndPlacement(applicationId)
            .orElseThrow(() -> new ResourceNotFoundException("Application not found."));

        Student student = application.getStudent();
        Placement offer = application.getPlacement();

        if (Boolean.TRUE.equals(request.acceptance())) {
            if (student.getPlacement() != null && !student.getPlacement().getId().equals(offer.getId())) {
                throw new ConflictException("Student is already placed with another organisation.");
            }
            if (!Boolean.TRUE.equals(application.getAcceptance())) {
                long acceptedCount = placementStudentRepository.countByPlacement_IdAndAcceptanceTrue(offer.getId());
                if (acceptedCount >= offer.getIntake()) {
                    throw new ConflictException("Offer intake capacity has already been reached.");
                }
            }
            student.setPlacement(offer);
            studentRepository.save(student);
        } else if (student.getPlacement() != null && student.getPlacement().getId().equals(offer.getId())) {
            student.setPlacement(null);
            studentRepository.save(student);
        }

        application.setAcceptance(request.acceptance());
        application.setComments(request.comments() != null && !request.comments().isBlank()
            ? request.comments().trim()
            : null);

        placementStudentRepository.save(application);
        PlacementStudent refreshed = placementStudentRepository.findByIdWithStudentAndPlacement(applicationId)
            .orElse(application);
        return toAdminApplicationDto(refreshed);
    }

    @Transactional(readOnly = true)
    public Resource downloadApplicantCv(Integer applicationId) {
        PlacementStudent application = placementStudentRepository.findByIdWithStudentAndPlacement(applicationId)
            .orElseThrow(() -> new ResourceNotFoundException("Application not found."));
        return cvStorageService.loadAsResource(application.getCvApplication());
    }

    private AdminApplicationDto toAdminApplicationDto(PlacementStudent ps) {
        Student s = ps.getStudent();
        String fileName = Paths.get(ps.getCvApplication()).getFileName().toString();
        return new AdminApplicationDto(
            ps.getId(),
            ps.getPlacement().getId(),
            ps.getPlacement().getOrganisation().getName(),
            ps.getPlacement().getProfile(),
            s.getStudentId(),
            s.getRollNumber(),
            s.getFirstName() + " " + s.getLastName(),
            s.getEmail(),
            s.getDomain() != null ? s.getDomain().getProgram() : null,
            s.getSpecialisation() != null ? s.getSpecialisation().getName() : null,
            s.getCgpa(),
            fileName,
            ps.getAbout(),
            ps.getAcceptance(),
            ps.getComments(),
            ps.getDate()
        );
    }
}
