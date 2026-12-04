package com.erp.placement_portal.service;

import com.erp.placement_portal.entity.PlacementFilter;
import com.erp.placement_portal.entity.Student;

import java.math.BigDecimal;
import java.util.List;

final class PlacementEligibilityHelper {

    private PlacementEligibilityHelper() {
    }

    static boolean matchesFilters(Student student, List<PlacementFilter> filters) {
        if (filters == null || filters.isEmpty()) {
            return true;
        }
        Integer studentDomainId = student.getDomain() != null ? student.getDomain().getDomainId() : null;
        Integer studentSpecId = student.getSpecialisation() != null ? student.getSpecialisation().getSpecialisationId() : null;

        return filters.stream().anyMatch(f -> {
            boolean domainOk = f.getDomain() == null
                || (studentDomainId != null && f.getDomain().getDomainId().equals(studentDomainId));
            boolean specOk = f.getSpecialisation() == null
                || (studentSpecId != null && f.getSpecialisation().getSpecialisationId().equals(studentSpecId));
            return domainOk && specOk;
        });
    }

    static boolean meetsMinimumGrade(BigDecimal computedCgpa, BigDecimal minimumGrade) {
        return minimumGrade == null || computedCgpa.compareTo(minimumGrade) >= 0;
    }

    static List<String> domainLabels(List<PlacementFilter> filters) {
        if (filters == null || filters.isEmpty() || filters.stream().anyMatch(f -> f.getDomain() == null)) {
            return List.of("All Domains");
        }
        return filters.stream()
            .map(f -> f.getDomain().getProgram() + " (" + f.getDomain().getBatch() + ")")
            .distinct()
            .toList();
    }

    static List<String> specialisationLabels(List<PlacementFilter> filters) {
        if (filters == null || filters.isEmpty() || filters.stream().anyMatch(f -> f.getSpecialisation() == null)) {
            return List.of("All Specialisations");
        }
        return filters.stream()
            .map(f -> f.getSpecialisation().getName())
            .distinct()
            .toList();
    }
}
