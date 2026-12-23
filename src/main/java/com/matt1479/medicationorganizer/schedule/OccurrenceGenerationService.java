package com.matt1479.medicationorganizer.schedule;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.matt1479.medicationorganizer.medications.Medication;
import com.matt1479.medicationorganizer.medications.MedicationRepository;
import com.matt1479.medicationorganizer.medications.MedicationSchedule;
import com.matt1479.medicationorganizer.medications.MedicationStatus;
import com.matt1479.medicationorganizer.medications.ScheduleDay;
import com.matt1479.medicationorganizer.medications.ScheduleTime;
import com.matt1479.medicationorganizer.organizers.Compartment;
import com.matt1479.medicationorganizer.organizers.TimeOfDay;

@Service
public class OccurrenceGenerationService {

    private final MedicationRepository medicationRepository;
    private final DoseOccurrenceRepository doseOccurrenceRepository;

    public OccurrenceGenerationService(
            MedicationRepository medicationRepository,
            DoseOccurrenceRepository doseOccurrenceRepository) {
        this.medicationRepository = medicationRepository;
        this.doseOccurrenceRepository = doseOccurrenceRepository;
    }

    @Transactional
    public void generate(Long userId, LocalDate from, LocalDate to) {
        List<DoseOccurrence> newOccurrences = new ArrayList<>();
        Set<OccurrenceKey> occurrenceKeys = doseOccurrenceRepository
                .findByUserIdAndScheduledDateBetweenOrderByScheduledDateAscScheduledTimeAscIdAsc(userId, from, to)
                .stream()
                .map(OccurrenceKey::from)
                .collect(Collectors.toCollection(HashSet::new));

        for (Medication medication : medicationRepository.findAllByUserId(userId)) {
            if (!isActiveOn(medication, from, to)) {
                continue;
            }

            for (MedicationSchedule schedule : medication.getSchedules()) {
                LocalDate firstDate = max(from, medication.getStartDate(), schedule.getValidFrom());
                LocalDate lastDate = min(to, medication.getEndDate(), schedule.getValidUntil());
                if (firstDate.isAfter(lastDate)
                        || (schedule.getReplacedAt() != null && schedule.getValidUntil() == null)) {
                    continue;
                }

                Set<DayOfWeek> scheduledDays = schedule.getDays().stream()
                        .map(ScheduleDay::getDayOfWeek)
                        .collect(Collectors.toSet());

                for (LocalDate date = firstDate; !date.isAfter(lastDate); date = date.plusDays(1)) {
                    if (!scheduledDays.contains(date.getDayOfWeek())) {
                        continue;
                    }

                    for (ScheduleTime scheduleTime : schedule.getTimes()) {
                        LocalTime time = scheduleTime.getTime();
                        OccurrenceKey key = new OccurrenceKey(schedule.getId(), date, time);
                        if (!occurrenceKeys.add(key)) {
                            continue;
                        }

                        Compartment compartment = findCompartment(medication, date, time, scheduleTime.getTimeOfDay());
                        newOccurrences.add(new DoseOccurrence(
                                medication.getUser(),
                                medication,
                                schedule,
                                medication.getUserOrganizer(),
                                compartment,
                                date,
                                time));
                    }
                }
            }
        }

        doseOccurrenceRepository.saveAll(newOccurrences);
    }

    private record OccurrenceKey(Long scheduleId, LocalDate date, LocalTime time) {

        private static OccurrenceKey from(DoseOccurrence occurrence) {
            return new OccurrenceKey(
                    occurrence.getSchedule().getId(),
                    occurrence.getScheduledDate(),
                    occurrence.getScheduledTime());
        }
    }

    private boolean isActiveOn(Medication medication, LocalDate from, LocalDate to) {
        return medication.getStatus() == MedicationStatus.ACTIVE
                && !medication.getStartDate().isAfter(to)
                && (medication.getEndDate() == null || !medication.getEndDate().isBefore(from));
    }

    private Compartment findCompartment(
            Medication medication,
            LocalDate date,
            LocalTime time,
            TimeOfDay timeOfDay) {

        List<Compartment> compartments = medication.getUserOrganizer().getOrganizer().getCompartments()
                .stream()
                .filter((compartment) -> compartment.getDayOfWeek() == date.getDayOfWeek())
                .toList();

        List<Compartment> matching = timeOfDay == null
                ? compartments.stream().filter((compartment) -> matchesTimeRange(compartment, time)).toList()
                : compartments.stream()
                        .filter((compartment) -> compartment.getTimeOfDay() == timeOfDay
                                && (!hasTimeRange(compartment) || matchesTimeRange(compartment, time)))
                        .toList();

        if (matching.isEmpty()) {
            matching = compartments.stream()
                    .filter((compartment) -> hasTimeRange(compartment) && matchesTimeRange(compartment, time))
                    .toList();
        }

        if (matching.size() != 1) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Could not uniquely map " + date.getDayOfWeek() + " at " + time
                            + " to a compartment for medication " + medication.getId() + ".");
        }

        return matching.get(0);
    }

    private boolean hasTimeRange(Compartment compartment) {
        return compartment.getTimeFrom() != null || compartment.getTimeTo() != null;
    }

    private boolean matchesTimeRange(Compartment compartment, LocalTime time) {
        return (compartment.getTimeFrom() == null || !time.isBefore(compartment.getTimeFrom()))
                && (compartment.getTimeTo() == null || !time.isAfter(compartment.getTimeTo()));
    }

    private LocalDate max(LocalDate first, LocalDate second, LocalDate third) {
        LocalDate result = first.isAfter(second) ? first : second;
        return result.isAfter(third) ? result : third;
    }

    private LocalDate min(LocalDate first, LocalDate second, LocalDate third) {
        LocalDate result = first;
        if (second != null && second.isBefore(result)) {
            result = second;
        }
        if (third != null && third.isBefore(result)) {
            result = third;
        }
        return result;
    }
}
