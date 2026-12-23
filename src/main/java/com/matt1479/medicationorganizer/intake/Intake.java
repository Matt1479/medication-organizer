package com.matt1479.medicationorganizer.intake;

import java.time.Instant;

import com.matt1479.medicationorganizer.schedule.DoseOccurrence;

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
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "intakes")
public class Intake {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "dose_occurrence_id", nullable = false)
    private DoseOccurrence doseOccurrence;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private IntakeStatus status;

    private Instant occurredAt;

    @NotNull
    @Column(nullable = false, updatable = false)
    private Instant recordedAt;

    @Column(columnDefinition = "text")
    private String note;

    protected Intake() {
    }

    public Intake(
            DoseOccurrence doseOccurrence,
            IntakeStatus status,
            Instant occurredAt,
            String note) {
        if (doseOccurrence == null || status == null) {
            throw new IllegalArgumentException("Dose occurrence and intake status are required.");
        }

        this.doseOccurrence = doseOccurrence;
        this.status = status;
        this.occurredAt = occurredAt;
        this.note = note;
    }

    public Long getId() {
        return id;
    }

    public DoseOccurrence getDoseOccurrence() {
        return doseOccurrence;
    }

    public IntakeStatus getStatus() {
        return status;
    }

    public Instant getOccurredAt() {
        return occurredAt;
    }

    public Instant getRecordedAt() {
        return recordedAt;
    }

    public String getNote() {
        return note;
    }

    @PrePersist
    protected void onCreate() {
        recordedAt = Instant.now();
    }
}
