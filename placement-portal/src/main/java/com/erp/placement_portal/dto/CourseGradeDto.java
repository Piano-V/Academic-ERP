package com.erp.placement_portal.dto;

import java.math.BigDecimal;

public record CourseGradeDto(
    String courseCode,
    String courseName,
    Integer credits,
    String letterGrade,
    BigDecimal gradePoints
) {
}
