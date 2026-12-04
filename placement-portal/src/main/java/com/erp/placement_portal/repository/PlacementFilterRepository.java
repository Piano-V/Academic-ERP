package com.erp.placement_portal.repository;

import com.erp.placement_portal.entity.PlacementFilter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PlacementFilterRepository extends JpaRepository<PlacementFilter, Integer> {

    @Query("SELECT pf FROM PlacementFilter pf LEFT JOIN FETCH pf.domain LEFT JOIN FETCH pf.specialisation WHERE pf.placement.id IN :placementIds")
    List<PlacementFilter> findByPlacementIds(@Param("placementIds") List<Integer> placementIds);

    @Query("SELECT pf FROM PlacementFilter pf LEFT JOIN FETCH pf.domain LEFT JOIN FETCH pf.specialisation WHERE pf.placement.id = :placementId")
    List<PlacementFilter> findByPlacementId(@Param("placementId") Integer placementId);
}
