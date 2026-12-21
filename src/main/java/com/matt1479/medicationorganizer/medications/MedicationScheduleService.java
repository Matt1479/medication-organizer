package com.matt1479.medicationorganizer.medications;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.server.ResponseStatusException;

import com.matt1479.medicationorganizer.medications.dto.MedicationResponse;
import com.matt1479.medicationorganizer.medications.dto.ScheduleTimeRequest;
import com.matt1479.medicationorganizer.medications.dto.UpdateMedicationScheduleRequest;

import jakarta.validation.Valid;

@Service
@Transactional
@Validated
public class MedicationScheduleService {

    private final MedicationService medicationService;

    public MedicationScheduleService(MedicationService medicationService) {
        this.medicationService = medicationService;
    }

    public MedicationResponse update(
            Long medicationId,
            @Valid UpdateMedicationScheduleRequest request) {

        Medication medication = medicationService.getOwnedMedication(medicationId);

        validateDateRange(medication, request);

        Set<DayOfWeek> uniqueDays = new HashSet<>(request.days());
        if (uniqueDays.size() != request.days().size()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Schedule contains duplicate days.");
        }

        Set<LocalTime> uniqueTimes = request.times().stream()
                .map((scheduleTimeRequest) -> scheduleTimeRequest.time())
                .collect(Collectors.toSet());

        if (uniqueTimes.size() != request.times().stream()
                .map(ScheduleTimeRequest::time).toList().size()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Schedule contains duplicate times.");
        }

        MedicationSchedule previousSchedule = medication.getSchedules()
                .stream()
                .filter((schedule) -> schedule.getReplacedAt() == null)
                .findFirst()
                .orElse(null);

        if (previousSchedule != null && isSameSchedule(previousSchedule, request)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "New schedule is the same as previous schedule.");
        }

        if (previousSchedule != null) {
            LocalDate dayBeforeNewSchedule = request.validFrom().minusDays(1);

            if (!dayBeforeNewSchedule.isBefore(previousSchedule.getValidFrom())) {
                if (previousSchedule.getValidUntil() == null
                        || previousSchedule.getValidUntil().isAfter(dayBeforeNewSchedule)) {
                    previousSchedule.setValidUntil(dayBeforeNewSchedule);
                }
            }

            previousSchedule.replace();
        }

        MedicationSchedule schedule = request.validUntil() == null
                ? new MedicationSchedule(request.validFrom())
                : new MedicationSchedule(request.validFrom(), request.validUntil());

        medication.addSchedule(schedule);

        request.days().forEach((day) -> schedule.addDay(new ScheduleDay(schedule, day)));

        request.times().forEach((timeRequest) -> {
            ScheduleTime scheduleTime = new ScheduleTime(
                    schedule, timeRequest.time());

            if (timeRequest.timeOfDay() != null) {
                scheduleTime.setTimeOfDay(timeRequest.timeOfDay());
            }

            schedule.addTime(scheduleTime);
        });

        return medicationService.saveAndConvert(medication);
    }

    private boolean isSameSchedule(
            MedicationSchedule existing,
            UpdateMedicationScheduleRequest request) {

        Set<DayOfWeek> existingDays = existing.getDays().stream()
                .map(ScheduleDay::getDayOfWeek)
                .collect(Collectors.toSet());

        Set<DayOfWeek> newDays = new HashSet<>(request.days());

        Set<LocalTime> existingTimes = existing.getTimes().stream()
                .map(ScheduleTime::getTime)
                .collect(Collectors.toSet());

        Set<LocalTime> newTimes = request.times().stream()
                .map(ScheduleTimeRequest::time)
                .collect(Collectors.toSet());

        return existingDays.equals(newDays)
                && existingTimes.equals(newTimes)
                && existing.getValidFrom().equals(request.validFrom())
                && Objects.equals(existing.getValidUntil(), request.validUntil());
    }

    private void validateDateRange(
            Medication medication,
            UpdateMedicationScheduleRequest request) {

        if (request.validUntil() != null
                && request.validFrom().isAfter(request.validUntil())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Schedule validUntil must not be before validFrom.");
        }

        if (request.validFrom().isBefore(LocalDate.now())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "A replacement schedule cannot start in the past.");
        }

        if (request.validFrom().isBefore(medication.getStartDate())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Schedule cannot start before the medication start date.");
        }

        if (medication.getEndDate() != null) {
            if (request.validFrom().isAfter(medication.getEndDate())
                    || request.validUntil() == null
                    || request.validUntil().isAfter(medication.getEndDate())) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Schedule dates cannot extend beyond the medication end date.");
            }
        }
    }

}
