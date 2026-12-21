package com.matt1479.medicationorganizer.medications.dto;

import com.matt1479.medicationorganizer.medications.MedicationStatus;

import jakarta.validation.constraints.NotNull;

public record UpdateMedicationStatusRequest(
        @NotNull MedicationStatus status) {
}
