package com.matt1479.medicationorganizer.schedule.dto;

import java.time.LocalDate;
import java.util.List;

public record WeeklyPlanResponse(
        LocalDate weekStart,
        LocalDate weekEnd,
        List<DailyPlanResponse> days) {
}
