package com.erp.placement_portal.dto;

import java.time.LocalDateTime;

public record StudentApplicationDto(
    Integer id,
    Integer placementId,
    String organisationName,
    String profile,
    String cvFileName,
    String about,
    Boolean acceptance,
    String comments,
    LocalDateTime date
) {
}
