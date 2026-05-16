package com.mediclinic.patient.service;

import com.mediclinic.patient.entity.MedicalHistory;
import com.mediclinic.patient.repository.MedicalHistoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class MedicalHistoryService {
    private final MedicalHistoryRepository repo;

    public MedicalHistoryService(MedicalHistoryRepository repo) { this.repo = repo; }

    public List<MedicalHistory> findByPatient(UUID patientId) {
        return repo.findByPatientIdOrderBySyncedAtDesc(patientId);
    }

    /** Simulated sync from an external EHR/records system. */
    public MedicalHistory syncFromExternal(UUID patientId, String sourceSystem) {
        MedicalHistory h = MedicalHistory.builder()
                .patientId(patientId)
                .sourceSystem(sourceSystem == null ? "EXTERNAL_EHR" : sourceSystem)
                .externalRecordId("EXT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .summary("Imported summary: prior visits, vaccinations, lab results.")
                .diagnoses("Hypertension (controlled), Seasonal Allergic Rhinitis")
                .medications("Lisinopril 10mg daily, Cetirizine 10mg PRN")
                .build();
        return repo.save(h);
    }

    public MedicalHistory save(MedicalHistory h) { return repo.save(h); }
}
