package com.matt1479.medicationorganizer.medications;

import java.time.DayOfWeek;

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
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "schedule_days", uniqueConstraints = {
        @UniqueConstraint(columnNames = { "schedule_id", "day_of_week" })
})
public class ScheduleDay {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "schedule_id", nullable = false)
    private MedicationSchedule schedule;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "day_of_week", nullable = false)
    private DayOfWeek dayOfWeek;

    protected ScheduleDay() {
    }

    public ScheduleDay(MedicationSchedule schedule, DayOfWeek dayOfWeek) {
        if (schedule == null) {
            throw new IllegalArgumentException("Schedule is required.");
        }

        if (dayOfWeek == null) {
            throw new IllegalArgumentException("Day of week is required.");
        }

        this.schedule = schedule;
        this.dayOfWeek = dayOfWeek;
    }

    @Override
    public String toString() {
        return String.format(
                "ScheduleDay[id=%s, dayOfWeek='%s']",
                id, dayOfWeek);
    }

    public Long getId() {
        return id;
    }

    public MedicationSchedule getSchedule() {
        return schedule;
    }

    public void setSchedule(MedicationSchedule schedule) {
        if (schedule == null) {
            throw new IllegalArgumentException("Schedule is required.");
        }

        if (this.schedule != null && this.schedule != schedule) {
            throw new IllegalArgumentException("Day already belongs to a different schedule.");
        }

        this.schedule = schedule;
    }

    public DayOfWeek getDayOfWeek() {
        return dayOfWeek;
    }

    public void setDayOfWeek(DayOfWeek dayOfWeek) {
        if (dayOfWeek == null) {
            throw new IllegalArgumentException("Day of week is required.");
        }

        this.dayOfWeek = dayOfWeek;
    }

}
