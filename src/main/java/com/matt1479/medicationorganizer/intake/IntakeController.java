package com.matt1479.medicationorganizer.intake;

import java.time.LocalDate;
import java.util.List;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.matt1479.medicationorganizer.intake.dto.IntakeResponse;

import jakarta.validation.constraints.NotNull;

@RestController
@RequestMapping("/api/intake")
@Validated
public class IntakeController {

    private final IntakeService intakeService;

    public IntakeController(IntakeService intakeService) {
        this.intakeService = intakeService;
    }

    @GetMapping
    public List<IntakeResponse> getHistory(
            @RequestParam @NotNull LocalDate from,
            @RequestParam @NotNull LocalDate to) {

        return intakeService.getHistory(from, to);
    }
}
