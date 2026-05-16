package com.mediclinic.patient.repository;

import com.mediclinic.patient.entity.AiAnalysis;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface AiAnalysisRepository extends JpaRepository<AiAnalysis, UUID> {
    List<AiAnalysis> findByPatientIdOrderByAnalyzedAtDesc(UUID patientId);
}
