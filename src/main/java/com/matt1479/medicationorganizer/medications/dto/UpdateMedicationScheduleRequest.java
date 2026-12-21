package com.matt1479.medicationorganizer.medications.dto;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public record UpdateMedicationScheduleRequest(
        @NotEmpty List<@NotNull DayOfWeek> days,
        @NotEmpty List<@NotNull @Valid ScheduleTimeRequest> times,
        @NotNull LocalDate validFrom,
        LocalDate validUntil) {
}
