package com.erp.placement_portal.repository;

import com.erp.placement_portal.entity.Placement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PlacementRepository extends JpaRepository<Placement, Integer> {

    @Query("SELECT p FROM Placement p JOIN FETCH p.organisation ORDER BY p.id")
    List<Placement> findAllWithOrganisation();

    @Query("SELECT p FROM Placement p JOIN FETCH p.organisation WHERE p.id = :id")
    Optional<Placement> findByIdWithOrganisation(@Param("id") Integer id);
}
