package com.matt1479.medicationorganizer.medications.dto;

import java.time.LocalTime;

import com.matt1479.medicationorganizer.organizers.TimeOfDay;

import jakarta.validation.constraints.NotNull;

public record ScheduleTimeRequest(
        @NotNull LocalTime time,
        TimeOfDay timeOfDay) {
}
