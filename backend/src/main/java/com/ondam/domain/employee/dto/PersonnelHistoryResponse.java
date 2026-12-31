package com.ondam.domain.employee.dto;

import com.ondam.domain.employee.entity.PersonnelHistory;
import com.ondam.domain.employee.entity.PersonnelHistoryType;
import java.time.LocalDate;

public record PersonnelHistoryResponse(Long id, PersonnelHistoryType type, String content, LocalDate effectiveDate) {

    public static PersonnelHistoryResponse from(PersonnelHistory history) {
        return new PersonnelHistoryResponse(
                history.getId(), history.getType(), history.getContent(), history.getEffectiveDate());
    }
}
