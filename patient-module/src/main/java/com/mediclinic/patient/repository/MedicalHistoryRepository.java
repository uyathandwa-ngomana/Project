package com.mediclinic.patient.repository;

import com.mediclinic.patient.entity.MedicalHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface MedicalHistoryRepository extends JpaRepository<MedicalHistory, UUID> {
    List<MedicalHistory> findByPatientIdOrderBySyncedAtDesc(UUID patientId);
}
