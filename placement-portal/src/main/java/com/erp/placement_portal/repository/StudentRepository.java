package com.erp.placement_portal.repository;

import com.erp.placement_portal.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Integer> {

    @Query("SELECT s FROM Student s LEFT JOIN FETCH s.domain LEFT JOIN FETCH s.specialisation LEFT JOIN FETCH s.placement p LEFT JOIN FETCH p.organisation WHERE LOWER(s.email) = LOWER(:email)")
    Optional<Student> findWithDetailsByEmailIgnoreCase(@Param("email") String email);
}
