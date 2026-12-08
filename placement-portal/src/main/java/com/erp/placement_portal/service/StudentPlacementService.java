package com.erp.placement_portal.service;

import com.erp.placement_portal.dto.CourseGradeDto;
import com.erp.placement_portal.dto.PlacementOfferDto;
import com.erp.placement_portal.dto.StudentApplicationDto;
import com.erp.placement_portal.dto.StudentProfileDto;
import com.erp.placement_portal.entity.Placement;
import com.erp.placement_portal.entity.PlacementFilter;
import com.erp.placement_portal.entity.PlacementStudent;
import com.erp.placement_portal.entity.Student;
import com.erp.placement_portal.entity.StudentCourse;
import com.erp.placement_portal.exception.BadRequestException;
import com.erp.placement_portal.exception.ConflictException;
import com.erp.placement_portal.exception.ForbiddenException;
import com.erp.placement_portal.exception.ResourceNotFoundException;
import com.erp.placement_portal.repository.PlacementFilterRepository;
import com.erp.placement_portal.repository.PlacementRepository;
import com.erp.placement_portal.repository.PlacementStudentRepository;
import com.erp.placement_portal.repository.StudentCourseRepository;
import com.erp.placement_portal.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StudentPlacementService {

    private final StudentRepository studentRepository;
    private final StudentCourseRepository studentCourseRepository;
    private final PlacementRepository placementRepository;
    private final PlacementFilterRepository placementFilterRepository;
    private final PlacementStudentRepository placementStudentRepository;
    private final CvStorageService cvStorageService;

    @Transactional
    public StudentProfileDto getStudentProfile(String email) {
        Student student = loadStudent(email);
        List<StudentCourse> courses = studentCourseRepository.findAllByStudentIdWithDetails(student.getStudentId());
        GradeSummary summary = computeAndSyncGrade(student, courses);

        List<CourseGradeDto> courseDtos = courses.stream()
            .map(sc -> new CourseGradeDto(
                sc.getCourse().getCourseCode(),
                sc.getCourse().getName(),
                sc.getCourse().getCredits(),
                sc.getGrade() != null ? sc.getGrade().getLetterGrade() : "In Progress",
                sc.getGrade() != null ? sc.getGrade().getGradePoints() : null
            ))
            .toList();

        return new StudentProfileDto(
            student.getStudentId(),
            student.getRollNumber(),
            student.getFirstName(),
            student.getLastName(),
            student.getEmail(),
            student.getGraduationYear(),
            student.getDomain() != null ? student.getDomain().getProgram() : null,
            student.getDomain() != null ? student.getDomain().getBatch() : null,
            student.getSpecialisation() != null ? student.getSpecialisation().getCode() : null,
            student.getSpecialisation() != null ? student.getSpecialisation().getName() : null,
            summary.cgpa(),
            summary.totalCredits(),
            student.getPlacement() != null,
            student.getPlacement() != null ? student.getPlacement().getOrganisation().getName() : null,
            student.getPlacement() != null ? student.getPlacement().getProfile() : null,
            courseDtos
        );
    }

    @Transactional
    public List<PlacementOfferDto> getEligibleOffers(String email) {
        Student student = loadStudent(email);
        List<StudentCourse> courses = studentCourseRepository.findAllByStudentIdWithDetails(student.getStudentId());
        GradeSummary summary = computeAndSyncGrade(student, courses);

        List<Placement> allOffers = placementRepository.findAllWithOrganisation();
        if (allOffers.isEmpty()) {
            return List.of();
        }

        List<Integer> offerIds = allOffers.stream().map(Placement::getId).toList();
        Map<Integer, List<PlacementFilter>> filtersByOffer = placementFilterRepository.findByPlacementIds(offerIds)
            .stream()
            .collect(Collectors.groupingBy(pf -> pf.getPlacement().getId()));

        Set<Integer> appliedOfferIds = placementStudentRepository.findByStudentIdWithOffer(student.getStudentId())
            .stream()
            .map(ps -> ps.getPlacement().getId())
            .collect(Collectors.toSet());

        return allOffers.stream()
            .filter(offer -> {
                List<PlacementFilter> filters = filtersByOffer.getOrDefault(offer.getId(), List.of());
                return PlacementEligibilityHelper.matchesFilters(student, filters)
                    && PlacementEligibilityHelper.meetsMinimumGrade(summary.cgpa(), offer.getMinimumGrade());
            })
            .map(offer -> {
                List<PlacementFilter> filters = filtersByOffer.getOrDefault(offer.getId(), List.of());
                long acceptedCount = placementStudentRepository.countByPlacement_IdAndAcceptanceTrue(offer.getId());
                return new PlacementOfferDto(
                    offer.getId(),
                    offer.getOrganisation().getName(),
                    offer.getOrganisation().getAddress(),
                    offer.getProfile(),
                    offer.getDescription(),
                    offer.getIntake(),
                    acceptedCount,
                    offer.getMinimumGrade(),
                    PlacementEligibilityHelper.domainLabels(filters),
                    PlacementEligibilityHelper.specialisationLabels(filters),
                    appliedOfferIds.contains(offer.getId())
                );
            })
            .toList();
    }

    @Transactional
    public StudentApplicationDto applyToOffer(String email, Integer placementId, MultipartFile cv, String about) {
        Student student = loadStudent(email);
        if (student.getPlacement() != null) {
            throw new ConflictException("You have already been placed and cannot apply to additional offers.");
        }

        Placement offer = placementRepository.findByIdWithOrganisation(placementId)
            .orElseThrow(() -> new ResourceNotFoundException("Placement offer not found."));

        if (placementStudentRepository.existsByPlacement_IdAndStudent_StudentId(placementId, student.getStudentId())) {
            throw new ConflictException("You have already applied to this placement offer.");
        }

        List<StudentCourse> courses = studentCourseRepository.findAllByStudentIdWithDetails(student.getStudentId());
        GradeSummary summary = computeAndSyncGrade(student, courses);

        List<PlacementFilter> filters = placementFilterRepository.findByPlacementId(placementId);
        if (!PlacementEligibilityHelper.matchesFilters(student, filters)) {
            throw new ForbiddenException("You are not eligible for this offer based on your domain or specialisation.");
        }
        if (!PlacementEligibilityHelper.meetsMinimumGrade(summary.cgpa(), offer.getMinimumGrade())) {
            throw new ForbiddenException("Your computed CGPA (" + summary.cgpa()
                + ") is below the required minimum (" + offer.getMinimumGrade() + ").");
        }

        long acceptedCount = placementStudentRepository.countByPlacement_IdAndAcceptanceTrue(placementId);
        if (acceptedCount >= offer.getIntake()) {
            throw new ConflictException("Intake capacity for this offer has already been filled.");
        }

        String trimmedAbout = about != null && !about.isBlank() ? about.trim() : null;
        if (trimmedAbout != null && trimmedAbout.length() > 1000) {
            throw new BadRequestException("Cover note cannot exceed 1000 characters.");
        }

        String storedCv = cvStorageService.store(cv, student.getStudentId(), placementId);

        PlacementStudent application = new PlacementStudent();
        application.setPlacement(offer);
        application.setStudent(student);
        application.setCvApplication(storedCv);
        application.setAbout(trimmedAbout);
        application.setAcceptance(null);
        application.setDate(LocalDateTime.now());

        PlacementStudent saved = placementStudentRepository.save(application);
        return toStudentApplicationDto(saved);
    }

    @Transactional(readOnly = true)
    public List<StudentApplicationDto> getMyApplications(String email) {
        Student student = loadStudent(email);
        return placementStudentRepository.findByStudentIdWithOffer(student.getStudentId()).stream()
            .map(this::toStudentApplicationDto)
            .toList();
    }

    @Transactional(readOnly = true)
    public Resource downloadOwnCv(String email, Integer applicationId) {
        Student student = loadStudent(email);
        PlacementStudent application = placementStudentRepository.findByIdWithStudentAndPlacement(applicationId)
            .orElseThrow(() -> new ResourceNotFoundException("Application not found."));

        if (!application.getStudent().getStudentId().equals(student.getStudentId())) {
            throw new ForbiddenException("You can only download your own CV.");
        }
        return cvStorageService.loadAsResource(application.getCvApplication());
    }

    @Transactional
    public void withdrawPendingApplication(String email, Integer applicationId) {
        Student student = loadStudent(email);
        PlacementStudent application = placementStudentRepository.findByIdWithStudentAndPlacement(applicationId)
            .orElseThrow(() -> new ResourceNotFoundException("Application not found."));

        if (!application.getStudent().getStudentId().equals(student.getStudentId())) {
            throw new ForbiddenException("You can only withdraw your own application.");
        }
        if (application.getAcceptance() != null) {
            throw new ConflictException("Only pending applications can be withdrawn.");
        }

        String cvFile = application.getCvApplication();
        placementStudentRepository.delete(application);
        cvStorageService.deleteQuietly(cvFile);
    }

    private Student loadStudent(String email) {
        return studentRepository.findWithDetailsByEmailIgnoreCase(email)
            .orElseThrow(() -> new ResourceNotFoundException("No student profile found for " + email));
    }

    private GradeSummary computeAndSyncGrade(Student student, List<StudentCourse> courses) {
        BigDecimal weightedSum = BigDecimal.ZERO;
        int totalCredits = 0;

        for (StudentCourse sc : courses) {
            if (sc.getGrade() != null && sc.getCourse().getCredits() != null && sc.getCourse().getCredits() > 0) {
                BigDecimal credits = BigDecimal.valueOf(sc.getCourse().getCredits());
                weightedSum = weightedSum.add(sc.getGrade().getGradePoints().multiply(credits));
                totalCredits += sc.getCourse().getCredits();
            }
        }

        BigDecimal cgpa = totalCredits > 0
            ? weightedSum.divide(BigDecimal.valueOf(totalCredits), 2, RoundingMode.HALF_UP)
            : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

        if (student.getCgpa() == null || student.getCgpa().compareTo(cgpa) != 0
            || student.getTotalCredits() == null || !student.getTotalCredits().equals(totalCredits)) {
            student.setCgpa(cgpa);
            student.setTotalCredits(totalCredits);
            studentRepository.save(student);
        }

        return new GradeSummary(cgpa, totalCredits);
    }

    private StudentApplicationDto toStudentApplicationDto(PlacementStudent ps) {
        String fileName = Paths.get(ps.getCvApplication()).getFileName().toString();
        return new StudentApplicationDto(
            ps.getId(),
            ps.getPlacement().getId(),
            ps.getPlacement().getOrganisation().getName(),
            ps.getPlacement().getProfile(),
            fileName,
            ps.getAbout(),
            ps.getAcceptance(),
            ps.getComments(),
            ps.getDate()
        );
    }

    private record GradeSummary(BigDecimal cgpa, int totalCredits) {
    }
}
