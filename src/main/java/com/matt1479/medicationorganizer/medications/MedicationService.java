package com.matt1479.medicationorganizer.medications;

import com.matt1479.medicationorganizer.medications.dto.CreateMedicationRequest;
import com.matt1479.medicationorganizer.medications.dto.MedicationResponse;
import com.matt1479.medicationorganizer.medications.dto.MedicationScheduleResponse;
import com.matt1479.medicationorganizer.medications.dto.ScheduleTimeResponse;
import com.matt1479.medicationorganizer.medications.dto.UpdateMedicationRequest;
import com.matt1479.medicationorganizer.medications.dto.UpdateMedicationStatusRequest;
import com.matt1479.medicationorganizer.organizers.UserOrganizer;
import com.matt1479.medicationorganizer.organizers.UserOrganizerRepository;
import com.matt1479.medicationorganizer.security.AuthorizationService;
import com.matt1479.medicationorganizer.security.CurrentUser;

import jakarta.validation.Valid;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
@Validated
public class MedicationService {

    private final AuthorizationService authorizationService;
    private final CurrentUser currentUser;
    private final MedicationRepository medicationRepository;
    private final UserOrganizerRepository userOrganizerRepository;

    public MedicationService(
            CurrentUser currentUser,
            MedicationRepository medicationRepository,
            UserOrganizerRepository userOrganizerRepository, AuthorizationService authorizationService) {

        this.userOrganizerRepository = userOrganizerRepository;
        this.medicationRepository = medicationRepository;
        this.currentUser = currentUser;
        this.authorizationService = authorizationService;
    }

    public MedicationResponse create(@Valid CreateMedicationRequest request) {
        UserOrganizer userOrganizer = userOrganizerRepository
                .findByIdAndUserId(request.userOrganizerId(), currentUser.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Organizer assignment not found."));

        if (!userOrganizer.isActive()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Cannot add medication to an inactive organizer.");
        }

        Medication medication = new Medication(
                userOrganizer.getUser(),
                userOrganizer,
                request.name(),
                request.startDate());

        try {
            medication.setStrength(request.strengthValue(), request.strengthUnit());
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }

        if (request.form() != null) {
            medication.setForm(request.form());
        }

        try {
            medication.setDose(request.doseAmount(), request.doseUnit());
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }

        try {
            medication.setEndDate(request.endDate());
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }

        return saveAndConvert(medication);
    }

    @Transactional(readOnly = true)
    public MedicationResponse getById(Long id) {
        Medication medication = medicationRepository.findByIdAndUserId(id, currentUser.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Medication not found."));

        return toResponse(medication);
    }

    @Transactional(readOnly = true)
    public List<MedicationResponse> getAll() {
        authorizationService.requireAdmin();

        List<MedicationResponse> medicationResponses = new ArrayList<>();

        medicationRepository.findAll()
                .forEach((medication) -> medicationResponses.add(toResponse(medication)));

        return medicationResponses;
    }

    @Transactional(readOnly = true)
    public List<MedicationResponse> getAllOwned() {
        List<MedicationResponse> medicationResponses = new ArrayList<>();

        medicationRepository.findAllByUserId(currentUser.getId())
                .forEach((medication) -> medicationResponses.add(toResponse(medication)));

        return medicationResponses;
    }

    public MedicationResponse update(Long id, @Valid UpdateMedicationRequest request) {
        Medication medication = getOwnedMedication(id);

        medication.setName(request.name());

        if (request.doseAmount() != null || request.doseUnit() != null) {
            try {
                medication.setDose(request.doseAmount(), request.doseUnit());
            } catch (IllegalArgumentException e) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
            }
        }

        if (request.strengthValue() != null || request.strengthUnit() != null) {
            try {
                medication.setStrength(request.strengthValue(), request.strengthUnit());
            } catch (IllegalArgumentException e) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
            }
        }

        if (request.form() != null) {
            medication.setForm(request.form());
        }

        validateScheduleDates(medication, request.startDate(), request.endDate());

        try {
            medication.setDate(request.startDate(), request.endDate());
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }

        return saveAndConvert(medication);
    }

    public MedicationResponse updateStatus(
            Long id,
            @Valid UpdateMedicationStatusRequest request) {

        Medication medication = getOwnedMedication(id);
        medication.setStatus(request.status());

        return saveAndConvert(medication);
    }

    Medication getOwnedMedication(Long id) {
        Medication medication = medicationRepository
                .findByIdAndUserId(id, currentUser.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Medication not found."));

        return medication;
    }

    MedicationResponse saveAndConvert(Medication medication) {
        return toResponse(medicationRepository.save(medication));
    }

    private MedicationResponse toResponse(Medication medication) {
        List<MedicationScheduleResponse> schedules = medication.getSchedules()
                .stream()
                .sorted(Comparator.comparing((schedule) -> schedule.getValidFrom()))
                .map(
                        (schedule) -> new MedicationScheduleResponse(
                                schedule.getId(),
                                schedule.getDays().stream()
                                        .map((day) -> day.getDayOfWeek())
                                        .sorted(Comparator.comparing(DayOfWeek::getValue))
                                        .toList(),
                                schedule.getTimes().stream()
                                        .sorted(Comparator.comparing(ScheduleTime::getTime))
                                        .map((time) -> new ScheduleTimeResponse(time.getTime(), time.getTimeOfDay()))
                                        .toList(),
                                schedule.getValidFrom(),
                                schedule.getValidUntil(),
                                schedule.getCreatedAt(),
                                schedule.getReplacedAt()))
                .toList();

        return new MedicationResponse(
                medication.getId(),
                medication.getUser().getId(),
                medication.getUserOrganizer().getId(),
                schedules,
                medication.getName(),
                medication.getStrengthValue(),
                medication.getStrengthUnit(),
                medication.getForm(),
                medication.getDoseAmount(),
                medication.getDoseUnit(),
                medication.getStartDate(),
                medication.getEndDate(),
                medication.getStatus(),
                medication.getCreatedAt(),
                medication.getUpdatedAt());
    }

    private void validateScheduleDates(
            Medication medication,
            LocalDate startDate,
            LocalDate endDate) {

        for (MedicationSchedule schedule : medication.getSchedules()) {
            if (schedule.getReplacedAt() != null) {
                continue;
            }

            boolean startsWithinMedication = !schedule.getValidFrom().isBefore(startDate);

            boolean endsWithinMedication = endDate == null
                    || (schedule.getValidUntil() != null
                            && !schedule.getValidUntil().isAfter(endDate)
                            && !schedule.getValidFrom().isAfter(endDate));

            if (!startsWithinMedication || !endsWithinMedication) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Existing schedules must fit within the medication's new date range.");
            }
        }
    }

}
