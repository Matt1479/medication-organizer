package com.matt1479.medicationorganizer.schedule;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.matt1479.medicationorganizer.schedule.dto.DoseOccurrenceResponse;
import com.matt1479.medicationorganizer.security.CurrentUser;

@Service
@Transactional(readOnly = true)
public class DoseOccurrenceService {

    private final CurrentUser currentUser;
    private final DoseOccurrenceRepository doseOccurrenceRepository;

    public DoseOccurrenceService(
            CurrentUser currentUser,
            DoseOccurrenceRepository doseOccurrenceRepository) {
        this.currentUser = currentUser;
        this.doseOccurrenceRepository = doseOccurrenceRepository;
    }

    public DoseOccurrenceResponse getById(Long id) {
        DoseOccurrence occurrence = getOwnedOccurrence(id);
        var compartment = occurrence.getCompartment();
        var timeOfDay = occurrence.getSchedule().getTimes().stream()
                .filter((time) -> time.getTime().equals(occurrence.getScheduledTime()))
                .map((time) -> time.getTimeOfDay())
                .findFirst()
                .orElse(null);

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

    public DoseOccurrence getOwnedOccurrence(Long id) {
        return doseOccurrenceRepository.findByIdAndUserId(id, currentUser.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Dose occurrence not found."));
    }
}
