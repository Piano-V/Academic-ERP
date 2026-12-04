package com.erp.placement_portal.dto;

import java.math.BigDecimal;
import java.util.List;

public record AdminOfferDto(
    Integer id,
    String organisationName,
    String profile,
    Integer intake,
    long appliedCount,
    long acceptedCount,
    BigDecimal minimumGrade,
    List<String> eligibleDomains,
    List<String> eligibleSpecialisations
) {
}
