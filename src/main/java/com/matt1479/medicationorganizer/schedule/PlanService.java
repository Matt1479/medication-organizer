package com.matt1479.medicationorganizer.schedule;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.matt1479.medicationorganizer.organizers.TimeOfDay;
import com.matt1479.medicationorganizer.organizers.UserOrganizerRepository;
import com.matt1479.medicationorganizer.schedule.dto.DailyPlanResponse;
import com.matt1479.medicationorganizer.schedule.dto.DoseGroupResponse;
import com.matt1479.medicationorganizer.schedule.dto.DoseOccurrenceResponse;
import com.matt1479.medicationorganizer.schedule.dto.WeeklyPlanResponse;
import com.matt1479.medicationorganizer.security.CurrentUser;

@Service
public class PlanService {

    private final CurrentUser currentUser;
    private final UserOrganizerRepository userOrganizerRepository;
    private final DoseOccurrenceRepository doseOccurrenceRepository;
    private final OccurrenceGenerationService occurrenceGenerationService;

    public PlanService(
            CurrentUser currentUser,
            UserOrganizerRepository userOrganizerRepository,
            DoseOccurrenceRepository doseOccurrenceRepository,
            OccurrenceGenerationService occurrenceGenerationService) {
        this.currentUser = currentUser;
        this.userOrganizerRepository = userOrganizerRepository;
        this.doseOccurrenceRepository = doseOccurrenceRepository;
        this.occurrenceGenerationService = occurrenceGenerationService;
    }

    @Transactional
    public DailyPlanResponse getDailyPlan(LocalDate date, Long userOrganizerId) {
        Long userId = currentUser.getId();
        validateOrganizer(userId, userOrganizerId);
        occurrenceGenerationService.generate(userId, date, date);

        List<DoseOccurrence> occurrences = userOrganizerId == null
                ? doseOccurrenceRepository.findByUserIdAndScheduledDateOrderByScheduledTimeAscIdAsc(userId, date)
                : doseOccurrenceRepository
                        .findByUserIdAndScheduledDateAndUserOrganizerIdOrderByScheduledTimeAscIdAsc(
                                userId, date, userOrganizerId);

        return new DailyPlanResponse(date, group(occurrences));
    }

    @Transactional
    public WeeklyPlanResponse getWeeklyPlan(LocalDate weekStart, Long userOrganizerId) {
        Long userId = currentUser.getId();
        validateOrganizer(userId, userOrganizerId);

        LocalDate weekEnd = weekStart.plusDays(6);
        occurrenceGenerationService.generate(userId, weekStart, weekEnd);

        List<DoseOccurrence> occurrences = userOrganizerId == null
                ? doseOccurrenceRepository
                        .findByUserIdAndScheduledDateBetweenOrderByScheduledDateAscScheduledTimeAscIdAsc(
                                userId, weekStart, weekEnd)
                : doseOccurrenceRepository
                        .findByUserIdAndScheduledDateBetweenAndUserOrganizerIdOrderByScheduledDateAscScheduledTimeAscIdAsc(
                                userId, weekStart, weekEnd, userOrganizerId);

        Map<LocalDate, List<DoseOccurrence>> byDate = new LinkedHashMap<>();
        for (int day = 0; day < 7; day++) {
            byDate.put(weekStart.plusDays(day), new ArrayList<>());
        }
        occurrences.forEach((occurrence) -> byDate.get(occurrence.getScheduledDate()).add(occurrence));

        List<DailyPlanResponse> days = byDate.entrySet().stream()
                .map((entry) -> new DailyPlanResponse(entry.getKey(), group(entry.getValue())))
                .toList();

        return new WeeklyPlanResponse(weekStart, weekEnd, days);
    }

    private void validateOrganizer(Long userId, Long userOrganizerId) {
        if (userOrganizerId != null) {
            userOrganizerRepository.findByIdAndUserId(userOrganizerId, userId)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND, "Organizer assignment not found."));
        }
    }

    private List<DoseGroupResponse> group(List<DoseOccurrence> occurrences) {
        Map<GroupKey, List<DoseOccurrenceResponse>> groups = new LinkedHashMap<>();
        occurrences.stream()
                .sorted(Comparator.comparing(DoseOccurrence::getScheduledTime)
                        .thenComparing((occurrence) -> occurrence.getMedication().getName()))
                .forEach((occurrence) -> {
                    GroupKey key = new GroupKey(
                            occurrence.getScheduledTime(),
                            occurrence.getSchedule().getTimes().stream()
                                    .filter((time) -> time.getTime().equals(occurrence.getScheduledTime()))
                                    .map((time) -> time.getTimeOfDay())
                                    .findFirst()
                                    .orElse(null));
                    groups.computeIfAbsent(key, (ignored) -> new ArrayList<>())
                            .add(toResponse(occurrence, key.timeOfDay()));
                });

        return groups.entrySet().stream()
                .map((entry) -> new DoseGroupResponse(
                        entry.getKey().time(),
                        entry.getKey().timeOfDay(),
                        List.copyOf(entry.getValue())))
                .toList();
    }

    private DoseOccurrenceResponse toResponse(DoseOccurrence occurrence, TimeOfDay timeOfDay) {
        var compartment = occurrence.getCompartment();
        return new DoseOccurrenceResponse(
                occurrence.getId(),
                occurrence.getMedication().getId(),
                occurrence.getMedication().getName(),
                occurrence.getUserOrganizer().getId(),
                compartment.getId(),
                compartment.getPositionIndex(),
                compartment.getDayOfWeek(),
                compartment.getTimeOfDay(),
                compartment.getTimeFrom(),
                compartment.getTimeTo(),
                occurrence.getScheduledDate(),
                occurrence.getScheduledTime(),
                timeOfDay,
                occurrence.getStatus(),
                occurrence.getDoseAmountSnapshot(),
                occurrence.getDoseUnitSnapshot(),
                occurrence.getCreatedAt(),
                occurrence.getUpdatedAt());
    }

    private record GroupKey(LocalTime time, TimeOfDay timeOfDay) {
    }
}
