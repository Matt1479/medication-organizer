package com.matt1479.medicationorganizer.intake;

import java.time.LocalDate;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.matt1479.medicationorganizer.intake.dto.IntakeResponse;
import com.matt1479.medicationorganizer.intake.dto.IntakeRequest;
import com.matt1479.medicationorganizer.schedule.DoseOccurrence;
import com.matt1479.medicationorganizer.schedule.DoseOccurrenceService;
import com.matt1479.medicationorganizer.schedule.DoseStatus;
import com.matt1479.medicationorganizer.security.CurrentUser;

@Service
public class IntakeService {

    private final CurrentUser currentUser;
    private final DoseOccurrenceService doseOccurrenceService;
    private final IntakeRepository intakeRepository;

    public IntakeService(
            CurrentUser currentUser,
            DoseOccurrenceService doseOccurrenceService,
            IntakeRepository intakeRepository) {
        this.currentUser = currentUser;
        this.doseOccurrenceService = doseOccurrenceService;
        this.intakeRepository = intakeRepository;
    }

    @Transactional
    public IntakeResponse record(Long doseOccurrenceId, IntakeRequest request) {
        DoseOccurrence occurrence = doseOccurrenceService.getOwnedOccurrence(doseOccurrenceId);

        occurrence.recordIntake(toDoseStatus(request.status()));
        Intake intake = new Intake(
                occurrence,
                request.status(),
                request.occurredAt(),
                normalize(request.note()));

        return toResponse(intakeRepository.save(intake));
    }

    @Transactional(readOnly = true)
    public List<IntakeResponse> getHistory(LocalDate from, LocalDate to) {
        if (from.isAfter(to)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "The from date must not be after the to date.");
        }

        return intakeRepository
                .findHistoryByUserAndScheduledDateBetween(
                        currentUser.getId(), from, to)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private IntakeResponse toResponse(Intake intake) {
        DoseOccurrence occurrence = intake.getDoseOccurrence();
        return new IntakeResponse(
                intake.getId(),
                occurrence.getId(),
                occurrence.getMedication().getId(),
                occurrence.getMedication().getName(),
                occurrence.getUserOrganizer().getId(),
                occurrence.getCompartment().getId(),
                occurrence.getScheduledDate(),
                occurrence.getScheduledTime(),
                intake.getStatus(),
                intake.getOccurredAt(),
                intake.getRecordedAt(),
                intake.getNote());
    }

    private DoseStatus toDoseStatus(IntakeStatus status) {
        return switch (status) {
            case TAKEN -> DoseStatus.TAKEN;
            case SKIPPED -> DoseStatus.SKIPPED;
        };
    }

    private String normalize(String note) {
        return note == null || note.isBlank() ? null : note.trim();
    }
}
