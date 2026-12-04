package com.erp.placement_portal.dto;

import java.math.BigDecimal;
import java.util.List;

public record StudentProfileDto(
    Integer studentId,
    String rollNumber,
    String firstName,
    String lastName,
    String email,
    Integer graduationYear,
    String domainProgram,
    String domainBatch,
    String specialisationCode,
    String specialisationName,
    BigDecimal computedCgpa,
    Integer totalCredits,
    boolean placed,
    String placedOrganisation,
    String placedProfile,
    List<CourseGradeDto> courses
) {
}
