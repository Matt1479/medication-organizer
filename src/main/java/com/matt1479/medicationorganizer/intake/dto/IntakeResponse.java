package com.matt1479.medicationorganizer.intake.dto;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;

import com.matt1479.medicationorganizer.intake.IntakeStatus;

public record IntakeResponse(
        Long id,
        Long doseOccurrenceId,
        Long medicationId,
        String medicationName,
        Long userOrganizerId,
        Long compartmentId,
        LocalDate scheduledDate,
        LocalTime scheduledTime,
        IntakeStatus status,
        Instant occurredAt,
        Instant recordedAt,
        String note) {
}
