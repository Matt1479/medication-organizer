package com.matt1479.medicationorganizer.schedule.dto;

import java.time.LocalTime;
import java.util.List;

import com.matt1479.medicationorganizer.organizers.TimeOfDay;

public record DoseGroupResponse(
        LocalTime time,
        TimeOfDay timeOfDay,
        List<DoseOccurrenceResponse> doses) {
}
