package com.mediclinic.patient.service;

import com.mediclinic.patient.entity.AiAnalysis;
import com.mediclinic.patient.entity.Symptom;
import com.mediclinic.patient.repository.AiAnalysisRepository;
import com.mediclinic.patient.repository.SymptomRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class AiAnalysisService {
    private final AiAnalysisRepository repo;
    private final SymptomRepository symptomRepo;

    private static final Map<String, String[]> RULES = new LinkedHashMap<>();
    static {
        RULES.put("fever", new String[]{"Influenza", "Viral Infection"});
        RULES.put("cough", new String[]{"Bronchitis", "Common Cold"});
        RULES.put("chest pain", new String[]{"Angina", "Cardiac Event"});
        RULES.put("headache", new String[]{"Migraine", "Tension Headache"});
        RULES.put("rash", new String[]{"Allergic Reaction", "Dermatitis"});
        RULES.put("nausea", new String[]{"Gastroenteritis", "Food Poisoning"});
        RULES.put("fatigue", new String[]{"Anemia", "Hypothyroidism"});
        RULES.put("shortness of breath", new String[]{"Asthma", "Pneumonia"});
    }

    public AiAnalysisService(AiAnalysisRepository repo, SymptomRepository symptomRepo) {
        this.repo = repo;
        this.symptomRepo = symptomRepo;
    }

    public AiAnalysis analyze(Symptom symptom) {
        String text = symptom.getDescription().toLowerCase();
        Set<String> conditions = new LinkedHashSet<>();
        int matches = 0;
        for (var e : RULES.entrySet()) {
            if (text.contains(e.getKey())) {
                conditions.addAll(Arrays.asList(e.getValue()));
                matches++;
            }
        }
        if (conditions.isEmpty()) conditions.add("Unspecified — clinical assessment recommended");
        double confidence = Math.min(0.55 + matches * 0.12, 0.97);

        AiAnalysis a = AiAnalysis.builder()
                .symptomId(symptom.getId())
                .patientId(symptom.getPatientId())
                .predictedConditions(String.join(", ", conditions))
                .confidenceScore(Math.round(confidence * 100.0) / 100.0)
                .reviewStatus("PENDING")
                .build();
        return repo.save(a);
    }

    public List<AiAnalysis> findByPatient(UUID patientId) {
        return repo.findByPatientIdOrderByAnalyzedAtDesc(patientId);
    }

    public AiAnalysis review(UUID id, String status, String notes) {
        AiAnalysis a = repo.findById(id).orElseThrow(() -> new RuntimeException("Analysis not found"));
        a.setReviewStatus(status);
        a.setDoctorNotes(notes);
        a.setReviewedAt(LocalDateTime.now());
        return repo.save(a);
    }
}
