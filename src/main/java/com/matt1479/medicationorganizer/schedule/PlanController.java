package com.matt1479.medicationorganizer.schedule;

import java.time.DayOfWeek;
import java.time.LocalDate;

import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.matt1479.medicationorganizer.schedule.dto.DailyPlanResponse;
import com.matt1479.medicationorganizer.schedule.dto.WeeklyPlanResponse;

import jakarta.validation.constraints.NotNull;

@RestController
@RequestMapping("/api/plan")
@Validated
public class PlanController {

    private final PlanService planService;

    public PlanController(PlanService planService) {
        this.planService = planService;
    }

    @GetMapping("/daily")
    public DailyPlanResponse getDailyPlan(
            @RequestParam @NotNull LocalDate date,
            @RequestParam(required = false) Long userOrganizerId) {

        return planService.getDailyPlan(date, userOrganizerId);
    }

    @GetMapping("/weekly")
    public WeeklyPlanResponse getWeeklyPlan(
            @RequestParam @NotNull LocalDate weekStart,
            @RequestParam(required = false) Long userOrganizerId) {

        if (weekStart.getDayOfWeek() != DayOfWeek.MONDAY) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "The weekStart date must be a Monday.");
        }

        return planService.getWeeklyPlan(weekStart, userOrganizerId);
    }
}
