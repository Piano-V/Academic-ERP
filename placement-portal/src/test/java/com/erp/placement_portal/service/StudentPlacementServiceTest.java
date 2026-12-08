package com.erp.placement_portal.service;

import com.erp.placement_portal.dto.PlacementOfferDto;
import com.erp.placement_portal.dto.StudentApplicationDto;
import com.erp.placement_portal.dto.StudentProfileDto;
import com.erp.placement_portal.entity.Course;
import com.erp.placement_portal.entity.Domain;
import com.erp.placement_portal.entity.Grade;
import com.erp.placement_portal.entity.Organisation;
import com.erp.placement_portal.entity.Placement;
import com.erp.placement_portal.entity.PlacementFilter;
import com.erp.placement_portal.entity.PlacementStudent;
import com.erp.placement_portal.entity.Specialisation;
import com.erp.placement_portal.entity.Student;
import com.erp.placement_portal.entity.StudentCourse;
import com.erp.placement_portal.exception.BadRequestException;
import com.erp.placement_portal.exception.ConflictException;
import com.erp.placement_portal.exception.ForbiddenException;
import com.erp.placement_portal.repository.PlacementFilterRepository;
import com.erp.placement_portal.repository.PlacementRepository;
import com.erp.placement_portal.repository.PlacementStudentRepository;
import com.erp.placement_portal.repository.StudentCourseRepository;
import com.erp.placement_portal.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StudentPlacementServiceTest {

    @Mock
    private StudentRepository studentRepository;
    @Mock
    private StudentCourseRepository studentCourseRepository;
    @Mock
    private PlacementRepository placementRepository;
    @Mock
    private PlacementFilterRepository placementFilterRepository;
    @Mock
    private PlacementStudentRepository placementStudentRepository;

    @TempDir
    Path tempDir;

    private StudentPlacementService service;
    private Student student;
    private Domain cseDomain;
    private Domain eceDomain;
    private Specialisation aimlSpec;

    @BeforeEach
    void setUp() {
        CvStorageService cvStorageService = new CvStorageService(tempDir.toString());
        service = new StudentPlacementService(
            studentRepository,
            studentCourseRepository,
            placementRepository,
            placementFilterRepository,
            placementStudentRepository,
            cvStorageService
        );

        cseDomain = new Domain();
        cseDomain.setDomainId(1);
        cseDomain.setProgram("M.Tech CSE");
        cseDomain.setBatch("2026");

        eceDomain = new Domain();
        eceDomain.setDomainId(3);
        eceDomain.setProgram("M.Tech ECE");
        eceDomain.setBatch("2026");

        aimlSpec = new Specialisation();
        aimlSpec.setSpecialisationId(1);
        aimlSpec.setCode("AIML");
        aimlSpec.setName("AI & ML");

        student = new Student();
        student.setStudentId(1);
        student.setRollNumber("MT2026001");
        student.setFirstName("Karthik");
        student.setLastName("Reddy");
        student.setEmail("student@example.com");
        student.setDomain(cseDomain);
        student.setSpecialisation(aimlSpec);
    }

    @Test
    void computesWeightedCgpaDynamicallyAndIgnoresUngradedCourses() {
        when(studentRepository.findWithDetailsByEmailIgnoreCase("student@example.com"))
            .thenReturn(Optional.of(student));
        when(studentCourseRepository.findAllByStudentIdWithDetails(1))
            .thenReturn(List.of(
                enrolledCourse("CS511", 4, "A", "4.00"),
                enrolledCourse("CS512", 4, "A-", "3.70"),
                enrolledCourse("CS514", 4, null, null)
            ));
        when(studentRepository.save(any(Student.class))).thenAnswer(inv -> inv.getArgument(0));

        StudentProfileDto profile = service.getStudentProfile("student@example.com");

        assertEquals(new BigDecimal("3.85"), profile.computedCgpa());
        assertEquals(8, profile.totalCredits());
    }

    @Test
    void filtersOffersByDomainSpecialisationAndMinimumGrade() {
        when(studentRepository.findWithDetailsByEmailIgnoreCase("student@example.com"))
            .thenReturn(Optional.of(student));
        when(studentCourseRepository.findAllByStudentIdWithDetails(1))
            .thenReturn(List.of(enrolledCourse("CS511", 4, "A-", "3.70")));
        when(studentRepository.save(any(Student.class))).thenAnswer(inv -> inv.getArgument(0));

        Placement eligibleMatch = offer(1, "Google", "SWE", 5, "3.50");
        Placement wrongDomain = offer(2, "Qualcomm", "Firmware", 4, "3.00");
        Placement openToAll = offer(3, "Stripe", "Intern", 10, null);
        Placement gradeTooHigh = offer(4, "Atlassian", "Platform", 2, "3.90");

        when(placementRepository.findAllWithOrganisation())
            .thenReturn(List.of(eligibleMatch, wrongDomain, openToAll, gradeTooHigh));

        PlacementFilter f1 = filter(eligibleMatch, cseDomain, aimlSpec);
        PlacementFilter f2 = filter(wrongDomain, eceDomain, null);
        PlacementFilter f4 = filter(gradeTooHigh, cseDomain, aimlSpec);
        when(placementFilterRepository.findByPlacementIds(List.of(1, 2, 3, 4)))
            .thenReturn(List.of(f1, f2, f4));
        when(placementStudentRepository.findByStudentIdWithOffer(1)).thenReturn(List.of());
        when(placementStudentRepository.countByPlacement_IdAndAcceptanceTrue(any())).thenReturn(0L);

        List<PlacementOfferDto> offers = service.getEligibleOffers("student@example.com");

        assertEquals(List.of(1, 3), offers.stream().map(PlacementOfferDto::id).toList());
    }

    @Test
    void savesApplicationAndStoresPdfForEligibleOffer() {
        Placement openOffer = offer(3, "Stripe", "Intern", 10, null);
        when(studentRepository.findWithDetailsByEmailIgnoreCase("student@example.com"))
            .thenReturn(Optional.of(student));
        when(placementRepository.findByIdWithOrganisation(3)).thenReturn(Optional.of(openOffer));
        when(placementStudentRepository.existsByPlacement_IdAndStudent_StudentId(3, 1)).thenReturn(false);
        when(studentCourseRepository.findAllByStudentIdWithDetails(1))
            .thenReturn(List.of(enrolledCourse("CS511", 4, "A", "4.00")));
        when(studentRepository.save(any(Student.class))).thenAnswer(inv -> inv.getArgument(0));
        when(placementFilterRepository.findByPlacementId(3)).thenReturn(List.of());
        when(placementStudentRepository.countByPlacement_IdAndAcceptanceTrue(3)).thenReturn(0L);
        when(placementStudentRepository.save(any(PlacementStudent.class))).thenAnswer(inv -> {
            PlacementStudent saved = inv.getArgument(0);
            saved.setId(15);
            return saved;
        });

        StudentApplicationDto result = service.applyToOffer("student@example.com", 3, validPdf(), " Backend projects ");

        assertEquals(15, result.id());
        assertEquals("Stripe", result.organisationName());
        assertEquals("Backend projects", result.about());
        assertNull(result.acceptance());
        assertNotNull(result.date());
        assertTrue(result.cvFileName().endsWith(".pdf"));
    }

    @Test
    void rejectsDuplicateApplication() {
        Placement offer = offer(1, "Google", "SWE", 5, "3.50");
        when(studentRepository.findWithDetailsByEmailIgnoreCase("student@example.com"))
            .thenReturn(Optional.of(student));
        when(placementRepository.findByIdWithOrganisation(1)).thenReturn(Optional.of(offer));
        when(placementStudentRepository.existsByPlacement_IdAndStudent_StudentId(1, 1)).thenReturn(true);

        MockMultipartFile pdf = validPdf();
        assertThrows(ConflictException.class,
            () -> service.applyToOffer("student@example.com", 1, pdf, "Interested"));
    }

    @Test
    void rejectsNonPdfCvUpload() {
        Placement openOffer = offer(3, "Stripe", "Intern", 10, null);
        when(studentRepository.findWithDetailsByEmailIgnoreCase("student@example.com"))
            .thenReturn(Optional.of(student));
        when(placementRepository.findByIdWithOrganisation(3)).thenReturn(Optional.of(openOffer));
        when(placementStudentRepository.existsByPlacement_IdAndStudent_StudentId(3, 1)).thenReturn(false);
        when(studentCourseRepository.findAllByStudentIdWithDetails(1))
            .thenReturn(List.of(enrolledCourse("CS511", 4, "A", "4.00")));
        when(studentRepository.save(any(Student.class))).thenAnswer(inv -> inv.getArgument(0));
        when(placementFilterRepository.findByPlacementId(3)).thenReturn(List.of());
        when(placementStudentRepository.countByPlacement_IdAndAcceptanceTrue(3)).thenReturn(0L);

        MockMultipartFile textFile = new MockMultipartFile(
            "cv", "resume.txt", "text/plain", "not a pdf".getBytes(StandardCharsets.UTF_8)
        );
        assertThrows(BadRequestException.class,
            () -> service.applyToOffer("student@example.com", 3, textFile, null));
    }

    @Test
    void withdrawsPendingApplicationAndRejectsReviewedApplication() {
        PlacementStudent pending = new PlacementStudent();
        pending.setId(20);
        pending.setStudent(student);
        pending.setCvApplication("cv_s1_p3.pdf");
        pending.setAcceptance(null);

        when(studentRepository.findWithDetailsByEmailIgnoreCase("student@example.com"))
            .thenReturn(Optional.of(student));
        when(placementStudentRepository.findByIdWithStudentAndPlacement(20))
            .thenReturn(Optional.of(pending));

        service.withdrawPendingApplication("student@example.com", 20);
        verify(placementStudentRepository).delete(pending);

        pending.setAcceptance(true);
        assertThrows(ConflictException.class,
            () -> service.withdrawPendingApplication("student@example.com", 20));
    }

    @Test
    void rejectsApplicationWhenAlreadyPlaced() {
        student.setPlacement(offer(1, "Google", "SWE", 5, "3.50"));
        when(studentRepository.findWithDetailsByEmailIgnoreCase("student@example.com"))
            .thenReturn(Optional.of(student));

        MockMultipartFile pdf = validPdf();
        assertThrows(ConflictException.class,
            () -> service.applyToOffer("student@example.com", 3, pdf, "Interested"));
    }

    @Test
    void rejectsWithdrawByDifferentStudent() {
        Student otherStudent = new Student();
        otherStudent.setStudentId(2);

        PlacementStudent otherApp = new PlacementStudent();
        otherApp.setId(21);
        otherApp.setStudent(otherStudent);
        otherApp.setAcceptance(null);

        when(studentRepository.findWithDetailsByEmailIgnoreCase("student@example.com"))
            .thenReturn(Optional.of(student));
        when(placementStudentRepository.findByIdWithStudentAndPlacement(21))
            .thenReturn(Optional.of(otherApp));

        assertThrows(ForbiddenException.class,
            () -> service.withdrawPendingApplication("student@example.com", 21));
        verify(placementStudentRepository, never()).delete(any());
    }

    private StudentCourse enrolledCourse(String code, int credits, String letter, String points) {
        Course course = new Course();
        course.setCourseCode(code);
        course.setName(code);
        course.setCredits(credits);

        StudentCourse sc = new StudentCourse();
        sc.setStudent(student);
        sc.setCourse(course);
        if (letter != null) {
            Grade grade = new Grade();
            grade.setLetterGrade(letter);
            grade.setGradePoints(new BigDecimal(points));
            sc.setGrade(grade);
        }
        return sc;
    }

    private Placement offer(int id, String orgName, String profile, int intake, String minGrade) {
        Organisation org = new Organisation();
        org.setId(id);
        org.setName(orgName);

        Placement p = new Placement();
        p.setId(id);
        p.setOrganisation(org);
        p.setProfile(profile);
        p.setIntake(intake);
        p.setMinimumGrade(minGrade != null ? new BigDecimal(minGrade) : null);
        return p;
    }

    private PlacementFilter filter(Placement placement, Domain domain, Specialisation spec) {
        PlacementFilter pf = new PlacementFilter();
        pf.setPlacement(placement);
        pf.setDomain(domain);
        pf.setSpecialisation(spec);
        return pf;
    }

    private MockMultipartFile validPdf() {
        return new MockMultipartFile(
            "cv", "cv.pdf", "application/pdf", "%PDF-1.4 sample".getBytes(StandardCharsets.UTF_8)
        );
    }
}
