package com.matt1479.medicationorganizer.medications.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.matt1479.medicationorganizer.medications.DoseUnit;
import com.matt1479.medicationorganizer.medications.MedicationForm;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CreateMedicationRequest(
        @NotNull Long userOrganizerId,
        @NotBlank String name,
        @Positive BigDecimal strengthValue,
        String strengthUnit,
        MedicationForm form,
        @Positive BigDecimal doseAmount,
        DoseUnit doseUnit,
        @NotNull LocalDate startDate,
        LocalDate endDate) {
}
