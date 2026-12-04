package com.erp.placement_portal.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AdminApplicationDto(
    Integer id,
    Integer placementId,
    String organisationName,
    String profile,
    Integer studentId,
    String rollNumber,
    String studentName,
    String studentEmail,
    String domainProgram,
    String specialisationName,
    BigDecimal cgpa,
    String cvFileName,
    String about,
    Boolean acceptance,
    String comments,
    LocalDateTime date
) {
}
