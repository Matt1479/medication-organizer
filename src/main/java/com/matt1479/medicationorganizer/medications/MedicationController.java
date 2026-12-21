package com.matt1479.medicationorganizer.medications;

import com.matt1479.medicationorganizer.security.CurrentUser;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.matt1479.medicationorganizer.medications.dto.CreateMedicationRequest;
import com.matt1479.medicationorganizer.medications.dto.MedicationResponse;
import com.matt1479.medicationorganizer.medications.dto.UpdateMedicationRequest;
import com.matt1479.medicationorganizer.medications.dto.UpdateMedicationScheduleRequest;
import com.matt1479.medicationorganizer.medications.dto.UpdateMedicationStatusRequest;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/medications")
@Validated
public class MedicationController {

    private final CurrentUser currentUser;
    private final MedicationService medicationService;
    private final MedicationScheduleService medicationScheduleService;

    public MedicationController(
            MedicationService medicationService,
            MedicationScheduleService medicationScheduleService, CurrentUser currentUser) {

        this.medicationService = medicationService;
        this.medicationScheduleService = medicationScheduleService;
        this.currentUser = currentUser;
    }

    @PostMapping
    public ResponseEntity<MedicationResponse> create(
            @Valid @RequestBody CreateMedicationRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(medicationService.create(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<MedicationResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(medicationService.getById(id));
    }

    @GetMapping
    public ResponseEntity<List<MedicationResponse>> getAll() {
        return ResponseEntity.ok(medicationService.getAll());
    }

    @GetMapping("/me")
    public ResponseEntity<List<MedicationResponse>> getAllOwned() {
        return ResponseEntity.ok(medicationService.getAllOwned(currentUser.getId()));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<MedicationResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateMedicationRequest request) {

        return ResponseEntity.ok(medicationService.update(id, request));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<MedicationResponse> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateMedicationStatusRequest request) {

        return ResponseEntity.ok(medicationService.updateStatus(id, request));
    }

    @PatchMapping("/{id}/schedule")
    public ResponseEntity<MedicationResponse> updateSchedule(
            @PathVariable Long id,
            @Valid @RequestBody UpdateMedicationScheduleRequest request) {

        return ResponseEntity.ok(medicationScheduleService.update(id, request));
    }

}
