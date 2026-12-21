package com.matt1479.medicationorganizer.medications.dto;

import java.time.LocalTime;

import com.matt1479.medicationorganizer.organizers.TimeOfDay;

public record ScheduleTimeResponse(
        LocalTime time,
        TimeOfDay timeOfDay) {
}
