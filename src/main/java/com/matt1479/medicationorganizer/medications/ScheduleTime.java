package com.matt1479.medicationorganizer.medications;

import java.time.LocalTime;

import com.matt1479.medicationorganizer.organizers.TimeOfDay;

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
@Table(name = "schedule_times", uniqueConstraints = {
        @UniqueConstraint(columnNames = { "schedule_id", "time" })
})
public class ScheduleTime {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "schedule_id", nullable = false)
    private MedicationSchedule schedule;

    @NotNull
    @Column(nullable = false)
    private LocalTime time;

    @Enumerated(EnumType.STRING)
    @Column(name = "time_of_day")
    private TimeOfDay timeOfDay;

    protected ScheduleTime() {
    }

    public ScheduleTime(MedicationSchedule schedule, LocalTime time) {
        if (schedule == null) {
            throw new IllegalArgumentException("Schedule is required.");
        }

        if (time == null) {
            throw new IllegalArgumentException("Time is required.");
        }

        this.schedule = schedule;
        this.time = time;
    }

    @Override
    public String toString() {
        return String.format(
                "ScheduleTime[id=%s, time=%s, timeOfDay=%s]",
                id, time, timeOfDay);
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
            throw new IllegalArgumentException("Time already belongs to a different schedule.");
        }

        this.schedule = schedule;
    }

    public LocalTime getTime() {
        return time;
    }

    public void setTime(LocalTime time) {
        if (time == null) {
            throw new IllegalArgumentException("Time is required.");
        }

        this.time = time;
    }

    public TimeOfDay getTimeOfDay() {
        return timeOfDay;
    }

    public void setTimeOfDay(TimeOfDay timeOfDay) {
        this.timeOfDay = timeOfDay;
    }

}
