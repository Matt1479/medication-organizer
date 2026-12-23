package com.matt1479.medicationorganizer.schedule.dto;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;

import com.matt1479.medicationorganizer.medications.DoseUnit;
import com.matt1479.medicationorganizer.organizers.TimeOfDay;
import com.matt1479.medicationorganizer.schedule.DoseStatus;

public record DoseOccurrenceResponse(
        Long id,
        Long medicationId,
        String medicationName,
        Long userOrganizerId,
        Long compartmentId,
        int compartmentPosition,
        DayOfWeek compartmentDay,
        TimeOfDay compartmentTimeOfDay,
        LocalTime compartmentTimeFrom,
        LocalTime compartmentTimeTo,
        LocalDate scheduledDate,
        LocalTime scheduledTime,
        TimeOfDay timeOfDay,
        DoseStatus status,
        BigDecimal doseAmount,
        DoseUnit doseUnit,
        Instant createdAt,
        Instant updatedAt) {
}
