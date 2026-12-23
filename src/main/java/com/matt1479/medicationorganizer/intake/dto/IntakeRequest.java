package com.matt1479.medicationorganizer.intake.dto;

import java.time.Instant;

import com.matt1479.medicationorganizer.intake.IntakeStatus;

import jakarta.validation.constraints.NotNull;

public record IntakeRequest(
        @NotNull IntakeStatus status,
        Instant occurredAt,
        String note) {
}
