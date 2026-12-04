package com.erp.placement_portal.repository;

import com.erp.placement_portal.entity.PlacementStudent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PlacementStudentRepository extends JpaRepository<PlacementStudent, Integer> {

    boolean existsByPlacement_IdAndStudent_StudentId(Integer placementId, Integer studentId);

    long countByPlacement_IdAndAcceptanceTrue(Integer placementId);

    @Query("SELECT ps FROM PlacementStudent ps JOIN FETCH ps.placement p JOIN FETCH p.organisation WHERE ps.student.studentId = :studentId ORDER BY ps.date DESC")
    List<PlacementStudent> findByStudentIdWithOffer(@Param("studentId") Integer studentId);

    @Query("SELECT ps FROM PlacementStudent ps JOIN FETCH ps.student s LEFT JOIN FETCH s.domain LEFT JOIN FETCH s.specialisation JOIN FETCH ps.placement p JOIN FETCH p.organisation ORDER BY ps.date DESC")
    List<PlacementStudent> findAllWithDetails();

    @Query("SELECT ps FROM PlacementStudent ps JOIN FETCH ps.student s LEFT JOIN FETCH s.domain LEFT JOIN FETCH s.specialisation LEFT JOIN FETCH s.placement JOIN FETCH ps.placement p JOIN FETCH p.organisation WHERE ps.id = :id")
    Optional<PlacementStudent> findByIdWithStudentAndPlacement(@Param("id") Integer id);
}
