package com.matt1479.medicationorganizer.medications.dto;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public record MedicationScheduleResponse(
        Long id,
        List<DayOfWeek> days,
        List<ScheduleTimeResponse> times,
        LocalDate validFrom,
        LocalDate validUntil,
        Instant createdAt,
        Instant replacedAt) {
}
