package com.drone.server.api.medication.repository;

import com.drone.server.api.medication.entity.Medication;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MedicationRepository extends JpaRepository<Medication, Integer> {
    List<Medication> findByDroneId(Integer droneId);
}
