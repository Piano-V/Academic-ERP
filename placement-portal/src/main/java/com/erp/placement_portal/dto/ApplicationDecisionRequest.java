package com.erp.placement_portal.dto;

import jakarta.validation.constraints.Size;

public record ApplicationDecisionRequest(
    Boolean acceptance,
    @Size(max = 1000, message = "Comments cannot exceed 1000 characters.")
    String comments
) {
}
