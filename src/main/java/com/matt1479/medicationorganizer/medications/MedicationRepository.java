package com.matt1479.medicationorganizer.medications;

import java.util.Optional;

import org.springframework.data.repository.CrudRepository;
import java.util.List;

public interface MedicationRepository extends CrudRepository<Medication, Long> {

    List<Medication> findAllByUserId(Long userId);

    Optional<Medication> findByIdAndUserId(Long id, Long userId);

}
