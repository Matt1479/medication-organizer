package com.matt1479.medicationorganizer.medications;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.matt1479.medicationorganizer.organizers.UserOrganizer;
import com.matt1479.medicationorganizer.users.User;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "medications")
public class Medication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_organizer_id", nullable = false)
    private UserOrganizer userOrganizer;

    @OneToMany(mappedBy = "medication", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MedicationSchedule> schedules = new ArrayList<>();

    @NotNull
    @Column(nullable = false)
    private String name;

    private BigDecimal strengthValue;
    private String strengthUnit;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MedicationForm form = MedicationForm.TABLET;

    @NotNull
    @Column(nullable = false)
    private BigDecimal doseAmount;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DoseUnit doseUnit;

    @NotNull
    @Column(nullable = false)
    private LocalDate startDate;

    private LocalDate endDate;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MedicationStatus status = MedicationStatus.ACTIVE;

    @NotNull
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @NotNull
    @Column(nullable = false)
    private Instant updatedAt;

    protected Medication() {
    }

    public Medication(
            User user,
            UserOrganizer userOrganizer,
            String name,
            BigDecimal doseAmount,
            DoseUnit doseUnit,
            LocalDate startDate) {

        if (user == null) {
            throw new IllegalArgumentException("User is required.");
        }

        if (userOrganizer == null) {
            throw new IllegalArgumentException("User organizer is required.");
        }

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name is required.");
        }

        if (doseAmount == null || doseAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Dose amount must be positive.");
        }

        if (doseUnit == null) {
            throw new IllegalArgumentException("Dose unit is required.");
        }

        if (startDate == null) {
            throw new IllegalArgumentException("Start date is required.");
        }

        this.user = user;
        this.userOrganizer = userOrganizer;
        this.name = name.trim();
        this.doseAmount = doseAmount;
        this.doseUnit = doseUnit;
        this.startDate = startDate;
    }

    public Medication(
            User user,
            UserOrganizer userOrganizer,
            String name,
            BigDecimal strengthValue,
            String strengthUnit,
            BigDecimal doseAmount,
            DoseUnit doseUnit,
            LocalDate startDate,
            LocalDate endDate) {

        this(user, userOrganizer, name, doseAmount, doseUnit, startDate);

        if ((strengthValue == null) != (strengthUnit == null)) {
            throw new IllegalArgumentException(
                    "Strength value and unit must be provided together.");
        }

        if (strengthValue != null && strengthValue.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Strength value must be positive.");
        }

        if (strengthUnit != null && strengthUnit.isBlank()) {
            throw new IllegalArgumentException("Strength unit cannot be blank.");
        }

        validateDateRange(startDate, endDate);

        this.strengthValue = strengthValue;
        this.strengthUnit = strengthUnit;
        this.endDate = endDate;
    }

    @Override
    public String toString() {
        return String.format(
                "Medication[id=%s, name='%s', strengthValue=%s, strengthUnit='%s', form='%s', doseAmount=%s, doseUnit='%s', startDate=%s, endDate=%s, status='%s']",
                id, name, strengthValue, strengthUnit, form, doseAmount, doseUnit, startDate, endDate, status);
    }

    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public UserOrganizer getUserOrganizer() {
        return userOrganizer;
    }

    public List<MedicationSchedule> getSchedules() {
        return List.copyOf(schedules);
    }

    public void addSchedule(MedicationSchedule schedule) {
        validateSchedule(schedule);

        schedule.setMedication(this);
        this.schedules.add(schedule);
    }

    public void removeSchedule(MedicationSchedule schedule) {
        if (schedule == null || !schedules.remove(schedule)) {
            throw new IllegalArgumentException("Schedule does not exist.");
        }
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name is required.");
        }

        this.name = name.trim();
    }

    public BigDecimal getStrengthValue() {
        return strengthValue;
    }

    public String getStrengthUnit() {
        return strengthUnit;
    }

    public void setStrength(BigDecimal strengthValue, String strengthUnit) {
        if ((strengthValue == null) != (strengthUnit == null)) {
            throw new IllegalArgumentException(
                    "Strength value and unit must be provided together.");
        }

        if (strengthValue != null && strengthValue.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Strength value must be positive.");
        }

        if (strengthUnit != null && strengthUnit.isBlank()) {
            throw new IllegalArgumentException("Strength unit cannot be blank.");
        }

        this.strengthValue = strengthValue;
        this.strengthUnit = strengthUnit;
    }

    public MedicationForm getForm() {
        return form;
    }

    public void setForm(MedicationForm form) {
        if (form == null) {
            throw new IllegalArgumentException("Medication form is required.");
        }

        this.form = form;
    }

    public BigDecimal getDoseAmount() {
        return doseAmount;
    }

    public void setDoseAmount(BigDecimal doseAmount) {
        if (doseAmount == null || doseAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Dose amount must be positive.");
        }

        this.doseAmount = doseAmount;
    }

    public DoseUnit getDoseUnit() {
        return doseUnit;
    }

    public void setDoseUnit(DoseUnit doseUnit) {
        if (doseUnit == null) {
            throw new IllegalArgumentException("Dose unit is required.");
        }

        this.doseUnit = doseUnit;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        if (startDate == null) {
            throw new IllegalArgumentException("Start date is required.");
        }

        if (this.endDate != null) {
            validateDateRange(startDate, this.endDate);
        }

        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        if (endDate != null) {
            validateDateRange(this.startDate, endDate);
        }

        this.endDate = endDate;
    }

    public void setDate(LocalDate startDate, LocalDate endDate) {
        if (startDate == null) {
            throw new IllegalArgumentException("Start date is required.");
        }

        if (endDate != null) {
            validateDateRange(startDate, endDate);
        }

        this.startDate = startDate;
        this.endDate = endDate;
    }

    public MedicationStatus getStatus() {
        return status;
    }

    public void setStatus(MedicationStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("Medication status is required.");
        }

        this.status = status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    @PrePersist
    protected void onCreate() {
        Instant now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
    }

    private void validateSchedule(MedicationSchedule schedule) {
        if (schedule == null) {
            throw new IllegalArgumentException("Schedule is required.");
        }

        if (schedules.contains(schedule)) {
            throw new IllegalArgumentException("Schedule already exists.");
        }

        if (schedule.getMedication() != null && schedule.getMedication() != this) {
            throw new IllegalArgumentException("Schedule already belongs to another medication.");
        }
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
