package com.erp.placement_portal.service;

import com.erp.placement_portal.dto.AdminApplicationDto;
import com.erp.placement_portal.dto.ApplicationDecisionRequest;
import com.erp.placement_portal.entity.Domain;
import com.erp.placement_portal.entity.Organisation;
import com.erp.placement_portal.entity.Placement;
import com.erp.placement_portal.entity.PlacementStudent;
import com.erp.placement_portal.entity.Specialisation;
import com.erp.placement_portal.entity.Student;
import com.erp.placement_portal.exception.ConflictException;
import com.erp.placement_portal.repository.PlacementFilterRepository;
import com.erp.placement_portal.repository.PlacementRepository;
import com.erp.placement_portal.repository.PlacementStudentRepository;
import com.erp.placement_portal.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminPlacementServiceTest {

    @Mock
    private PlacementRepository placementRepository;
    @Mock
    private PlacementFilterRepository placementFilterRepository;
    @Mock
    private PlacementStudentRepository placementStudentRepository;
    @Mock
    private StudentRepository studentRepository;

    @TempDir
    Path tempDir;

    private AdminPlacementService service;
    private Student student;
    private Placement offer;
    private PlacementStudent application;

    @BeforeEach
    void setUp() {
        CvStorageService cvStorageService = new CvStorageService(tempDir.toString());
        service = new AdminPlacementService(
            placementRepository,
            placementFilterRepository,
            placementStudentRepository,
            studentRepository,
            cvStorageService
        );

        Domain domain = new Domain();
        domain.setDomainId(1);
        domain.setProgram("M.Tech CSE");

        Specialisation spec = new Specialisation();
        spec.setSpecialisationId(1);
        spec.setName("AIML");

        student = new Student();
        student.setStudentId(1);
        student.setRollNumber("MT2026001");
        student.setFirstName("Karthik");
        student.setLastName("Reddy");
        student.setEmail("student@example.com");
        student.setCgpa(new BigDecimal("3.90"));
        student.setDomain(domain);
        student.setSpecialisation(spec);

        Organisation org = new Organisation();
        org.setId(1);
        org.setName("Google India");

        offer = new Placement();
        offer.setId(1);
        offer.setOrganisation(org);
        offer.setProfile("Software Engineer");
        offer.setIntake(2);

        application = new PlacementStudent();
        application.setId(10);
        application.setPlacement(offer);
        application.setStudent(student);
        application.setCvApplication("cv_s1_p1.pdf");
        application.setDate(LocalDateTime.now());
    }

    @Test
    void acceptingApplicationMarksStudentAsPlaced() {
        when(placementStudentRepository.findByIdWithStudentAndPlacement(10))
            .thenReturn(Optional.of(application));
        when(placementStudentRepository.countByPlacement_IdAndAcceptanceTrue(1)).thenReturn(0L);

        AdminApplicationDto updated = service.updateDecision(
            10,
            new ApplicationDecisionRequest(true, "Selected after interview")
        );

        assertTrue(updated.acceptance());
        assertEquals("Selected after interview", updated.comments());
        assertEquals(offer, student.getPlacement());
    }

    @Test
    void rejectsAcceptanceWhenIntakeIsFull() {
        when(placementStudentRepository.findByIdWithStudentAndPlacement(10))
            .thenReturn(Optional.of(application));
        when(placementStudentRepository.countByPlacement_IdAndAcceptanceTrue(1)).thenReturn(2L);

        assertThrows(ConflictException.class,
            () -> service.updateDecision(10, new ApplicationDecisionRequest(true, null)));
    }

    @Test
    void revertingAcceptanceClearsStudentPlacement() {
        application.setAcceptance(true);
        student.setPlacement(offer);

        when(placementStudentRepository.findByIdWithStudentAndPlacement(10))
            .thenReturn(Optional.of(application));

        AdminApplicationDto updated = service.updateDecision(
            10,
            new ApplicationDecisionRequest(false, "Offer declined")
        );

        assertEquals(false, updated.acceptance());
        assertNull(student.getPlacement());
    }

    @Test
    void rejectsAcceptanceWhenStudentAlreadyPlacedElsewhere() {
        Organisation otherOrg = new Organisation();
        otherOrg.setId(2);
        otherOrg.setName("Microsoft");

        Placement otherOffer = new Placement();
        otherOffer.setId(2);
        otherOffer.setOrganisation(otherOrg);
        otherOffer.setProfile("SDE");
        otherOffer.setIntake(3);

        student.setPlacement(otherOffer);
        when(placementStudentRepository.findByIdWithStudentAndPlacement(10))
            .thenReturn(Optional.of(application));

        assertThrows(ConflictException.class,
            () -> service.updateDecision(10, new ApplicationDecisionRequest(true, "Selected")));
    }
}
