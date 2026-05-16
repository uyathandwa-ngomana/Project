package com.mediclinic.patient.repository;

import com.mediclinic.patient.entity.Symptom;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface SymptomRepository extends JpaRepository<Symptom, UUID> {
    List<Symptom> findByPatientIdOrderByReportedAtDesc(UUID patientId);
}
