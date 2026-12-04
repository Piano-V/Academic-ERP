package com.erp.placement_portal.dto;

import java.math.BigDecimal;
import java.util.List;

public record PlacementOfferDto(
    Integer id,
    String organisationName,
    String organisationAddress,
    String profile,
    String description,
    Integer intake,
    long acceptedCount,
    BigDecimal minimumGrade,
    List<String> eligibleDomains,
    List<String> eligibleSpecialisations,
    boolean alreadyApplied
) {
}
