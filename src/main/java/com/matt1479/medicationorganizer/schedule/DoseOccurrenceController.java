package com.matt1479.medicationorganizer.schedule;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.matt1479.medicationorganizer.intake.IntakeService;
import com.matt1479.medicationorganizer.intake.dto.IntakeResponse;
import com.matt1479.medicationorganizer.intake.dto.IntakeRequest;
import com.matt1479.medicationorganizer.schedule.dto.DoseOccurrenceResponse;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/dose-occurrences")
@Validated
public class DoseOccurrenceController {

    private final DoseOccurrenceService doseOccurrenceService;
    private final IntakeService intakeService;

    public DoseOccurrenceController(
            DoseOccurrenceService doseOccurrenceService,
            IntakeService intakeService) {

        this.doseOccurrenceService = doseOccurrenceService;
        this.intakeService = intakeService;
    }

    @GetMapping("/{id}")
    public DoseOccurrenceResponse getById(@PathVariable Long id) {
        return doseOccurrenceService.getById(id);
    }

    @PostMapping("/{id}/intake")
    public ResponseEntity<IntakeResponse> recordIntake(
            @PathVariable Long id,
            @Valid @RequestBody IntakeRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(intakeService.record(id, request));
    }
}
