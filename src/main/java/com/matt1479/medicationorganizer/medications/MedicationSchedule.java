package com.matt1479.medicationorganizer.medications;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "medication_schedules")
public class MedicationSchedule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "medication_id", nullable = false)
    private Medication medication;

    @NotNull
    @OneToMany(
            // ScheduleDay owns the foreign-key relationship
            mappedBy = "schedule", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ScheduleDay> days = new ArrayList<>();

    @NotNull
    @OneToMany(
            // ScheduleTime owns the foreign-key relationship
            mappedBy = "schedule", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ScheduleTime> times = new ArrayList<>();

    @NotNull
    @Column(nullable = false)
    private LocalDate validFrom;

    private LocalDate validUntil;

    @NotNull
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    private Instant replacedAt;

    protected MedicationSchedule() {
    }

    public MedicationSchedule(LocalDate validFrom) {
        if (validFrom == null) {
            throw new IllegalArgumentException("Valid from is required.");
        }

        this.validFrom = validFrom;
    }

    public MedicationSchedule(
            LocalDate validFrom,
            LocalDate validUntil) {

        this(validFrom);

        if (validUntil != null) {
            validateDateRange(this.validFrom, validUntil);
        }

        this.validUntil = validUntil;
    }

    @Override
    public String toString() {
        return String.format(
                "MedicationSchedule[id=%s, validFrom=%s, validUntil=%s, createdAt=%s, replacedAt=%s]",
                id, validFrom, validUntil, createdAt, replacedAt);
    }

    public Long getId() {
        return id;
    }

    public Medication getMedication() {
        return medication;
    }

    void setMedication(Medication medication) {
        if (medication == null) {
            throw new IllegalArgumentException("Medication is required.");
        }

        if (this.medication != null && this.medication != medication) {
            throw new IllegalArgumentException("Schedule is already associated with a different medication.");
        }

        this.medication = medication;
    }

    public List<ScheduleDay> getDays() {
        return List.copyOf(days);
    }

    public void addDay(ScheduleDay day) {
        if (day == null) {
            throw new IllegalArgumentException("Day is required.");
        }

        if (days.contains(day)) {
            throw new IllegalArgumentException("Day already exists.");
        }

        if (day.getSchedule() != null && day.getSchedule() != this) {
            throw new IllegalArgumentException("Day already belongs to another schedule.");
        }

        if (days.stream().anyMatch((existing) -> existing.getDayOfWeek() == day.getDayOfWeek())) {
            throw new IllegalArgumentException("Day already exists in schedule.");
        }

        day.setSchedule(this);
        days.add(day);
    }

    public void removeDay(ScheduleDay day) {
        if (day == null || !days.remove(day)) {
            throw new IllegalArgumentException("Day does not exist.");
        }
    }

    public List<ScheduleTime> getTimes() {
        return List.copyOf(times);
    }

    public void addTime(ScheduleTime time) {
        if (time == null) {
            throw new IllegalArgumentException("Time is required.");
        }

        if (times.contains(time)) {
            throw new IllegalArgumentException("Time already exists.");
        }

        if (time.getSchedule() != null && time.getSchedule() != this) {
            throw new IllegalArgumentException("Time already belongs to another schedule.");
        }

        if (times.stream().anyMatch((existing) -> existing.getTime().equals(time.getTime()))) {
            throw new IllegalArgumentException("Time already exists in schedule.");
        }

        time.setSchedule(this);
        times.add(time);
    }

    public void removeTime(ScheduleTime time) {
        if (time == null || !times.remove(time)) {
            throw new IllegalArgumentException("Time does not exist.");
        }
    }

    public LocalDate getValidFrom() {
        return validFrom;
    }

    public void setValidFrom(LocalDate validFrom) {
        if (validFrom == null) {
            throw new IllegalArgumentException("Valid from is required.");
        }

        if (this.validUntil != null) {
            validateDateRange(validFrom, this.validUntil);
        }

        this.validFrom = validFrom;
    }

    public LocalDate getValidUntil() {
        return validUntil;
    }

    public void setValidUntil(LocalDate validUntil) {
        if (validUntil != null) {
            validateDateRange(this.validFrom, validUntil);
        }

        this.validUntil = validUntil;
    }

    public void setDate(LocalDate validFrom, LocalDate validUntil) {
        if (validFrom == null) {
            throw new IllegalArgumentException("From is required.");
        }

        if (validUntil != null) {
            validateDateRange(validFrom, validUntil);
        }

        this.validFrom = validFrom;
        this.validUntil = validUntil;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getReplacedAt() {
        return replacedAt;
    }

    void replace() {
        if (replacedAt != null) {
            throw new IllegalStateException("Schedule has already been replaced.");
        }

        replacedAt = Instant.now();
    }

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
    }

    private static void validateDateRange(LocalDate from, LocalDate to) {
        if (from == null || to == null) {
            return;
        }

        if (from.isAfter(to)) {
            throw new IllegalArgumentException("The date range is invalid.");
        }
    }

}
