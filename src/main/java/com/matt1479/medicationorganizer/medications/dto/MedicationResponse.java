package com.matt1479.medicationorganizer.medications.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import com.matt1479.medicationorganizer.medications.DoseUnit;
import com.matt1479.medicationorganizer.medications.MedicationForm;
import com.matt1479.medicationorganizer.medications.MedicationStatus;

public record MedicationResponse(
        Long id,
        Long userId,
        Long userOrganizerId,
        List<MedicationScheduleResponse> schedules,
        String name,
        BigDecimal strengthValue,
        String strengthUnit,
        MedicationForm form,
        BigDecimal doseAmount,
        DoseUnit doseUnit,
        LocalDate startDate,
        LocalDate endDate,
        MedicationStatus status,
        Instant createdAt,
        Instant updatedAt) {
}
