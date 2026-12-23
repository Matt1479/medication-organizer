package com.matt1479.medicationorganizer.schedule;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.repository.CrudRepository;

public interface DoseOccurrenceRepository extends CrudRepository<DoseOccurrence, Long> {

    Optional<DoseOccurrence> findByIdAndUserId(Long id, Long userId);

    List<DoseOccurrence> findByUserIdAndScheduledDateOrderByScheduledTimeAscIdAsc(
            Long userId,
            LocalDate scheduledDate);

    List<DoseOccurrence> findByUserIdAndScheduledDateAndUserOrganizerIdOrderByScheduledTimeAscIdAsc(
            Long userId,
            LocalDate scheduledDate,
            Long userOrganizerId);

    List<DoseOccurrence> findByUserIdAndScheduledDateBetweenOrderByScheduledDateAscScheduledTimeAscIdAsc(
            Long userId,
            LocalDate from,
            LocalDate to);

    List<DoseOccurrence> findByUserIdAndScheduledDateBetweenAndUserOrganizerIdOrderByScheduledDateAscScheduledTimeAscIdAsc(
            Long userId,
            LocalDate from,
            LocalDate to,
            Long userOrganizerId);
}
