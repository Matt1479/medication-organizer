package com.matt1479.medicationorganizer.intake;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

public interface IntakeRepository extends CrudRepository<Intake, Long> {

    @Query("""
            select intake
            from Intake intake
            join fetch intake.doseOccurrence occurrence
            join fetch occurrence.medication
            join fetch occurrence.userOrganizer
            join fetch occurrence.compartment
            where occurrence.user.id = :userId
                and occurrence.scheduledDate between :from and :to
            order by intake.recordedAt asc
            """)
    List<Intake> findHistoryByUserAndScheduledDateBetween(
            @Param("userId")
            Long userId,
            @Param("from")
            LocalDate from,
            @Param("to")
            LocalDate to);
}
