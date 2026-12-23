package com.matt1479.medicationorganizer.schedule;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;

import com.matt1479.medicationorganizer.medications.DoseUnit;
import com.matt1479.medicationorganizer.medications.Medication;
import com.matt1479.medicationorganizer.medications.MedicationSchedule;
import com.matt1479.medicationorganizer.organizers.Compartment;
import com.matt1479.medicationorganizer.organizers.UserOrganizer;
import com.matt1479.medicationorganizer.users.User;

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
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "dose_occurrences", uniqueConstraints = {
        @UniqueConstraint(columnNames = { "schedule_id", "scheduled_date", "scheduled_time" })
})
public class DoseOccurrence {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "medication_id", nullable = false)
    private Medication medication;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "schedule_id", nullable = false)
    private MedicationSchedule schedule;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_organizer_id", nullable = false)
    private UserOrganizer userOrganizer;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "compartment_id", nullable = false)
    private Compartment compartment;

    @NotNull
    @Column(name = "scheduled_date", nullable = false)
    private LocalDate scheduledDate;

    @NotNull
    @Column(name = "scheduled_time", nullable = false)
    private LocalTime scheduledTime;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DoseStatus status = DoseStatus.PENDING;

    @Column(name = "dose_amount_snapshot")
    private BigDecimal doseAmountSnapshot;

    @Enumerated(EnumType.STRING)
    @Column(name = "dose_unit_snapshot")
    private DoseUnit doseUnitSnapshot;

    @NotNull
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @NotNull
    @Column(nullable = false)
    private Instant updatedAt;

    protected DoseOccurrence() {
    }

    public DoseOccurrence(
            User user,
            Medication medication,
            MedicationSchedule schedule,
            UserOrganizer userOrganizer,
            Compartment compartment,
            LocalDate scheduledDate,
            LocalTime scheduledTime) {

        if (user == null || medication == null || schedule == null || userOrganizer == null
                || compartment == null || scheduledDate == null || scheduledTime == null) {
            throw new IllegalArgumentException("Dose occurrence details are required.");
        }

        this.user = user;
        this.medication = medication;
        this.schedule = schedule;
        this.userOrganizer = userOrganizer;
        this.compartment = compartment;
        this.scheduledDate = scheduledDate;
        this.scheduledTime = scheduledTime;
        this.doseAmountSnapshot = medication.getDoseAmount();
        this.doseUnitSnapshot = medication.getDoseUnit();
    }

    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public Medication getMedication() {
        return medication;
    }

    public MedicationSchedule getSchedule() {
        return schedule;
    }

    public UserOrganizer getUserOrganizer() {
        return userOrganizer;
    }

    public Compartment getCompartment() {
        return compartment;
    }

    public LocalDate getScheduledDate() {
        return scheduledDate;
    }

    public LocalTime getScheduledTime() {
        return scheduledTime;
    }

    public DoseStatus getStatus() {
        return status;
    }

    public BigDecimal getDoseAmountSnapshot() {
        return doseAmountSnapshot;
    }

    public DoseUnit getDoseUnitSnapshot() {
        return doseUnitSnapshot;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void recordIntake(DoseStatus status) {
        if (status != DoseStatus.TAKEN && status != DoseStatus.SKIPPED) {
            throw new IllegalArgumentException("An intake status must be TAKEN or SKIPPED.");
        }

        this.status = status;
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
}
