package com.mediclinic.patient.controller;

import com.mediclinic.patient.entity.*;
import com.mediclinic.patient.repository.SymptomRepository;
import com.mediclinic.patient.service.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api")
@CrossOrigin
public class PatientController {

    private final PatientService patientService;
    private final AiAnalysisService aiService;
    private final MedicalHistoryService historyService;
    private final SymptomRepository symptomRepo;

    public PatientController(PatientService patientService,
                             AiAnalysisService aiService,
                             MedicalHistoryService historyService,
                             SymptomRepository symptomRepo) {
        this.patientService = patientService;
        this.aiService = aiService;
        this.historyService = historyService;
        this.symptomRepo = symptomRepo;
    }

    // Health
    @GetMapping("/health")
    public Map<String, Object> health() {
        return Map.of("status", "UP", "service", "patient-module");
    }

    // Patients
    @GetMapping("/patients")
    public List<Patient> list() { return patientService.findAll(); }

    @GetMapping("/patients/{id}")
    public Patient get(@PathVariable UUID id) { return patientService.findById(id); }

    @PostMapping("/patients")
    public Patient create(@RequestBody Patient p) { return patientService.create(p); }

    @PutMapping("/patients/{id}")
    public Patient update(@PathVariable UUID id, @RequestBody Patient p) {
        return patientService.update(id, p);
    }

    @DeleteMapping("/patients/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        patientService.delete(id);
        return ResponseEntity.noContent().build();
    }

    // Symptoms + AI analysis
    @PostMapping("/patients/{id}/symptoms")
    public Map<String, Object> reportSymptom(@PathVariable UUID id, @RequestBody Map<String, String> body) {
        Symptom s = Symptom.builder()
                .patientId(id)
                .description(body.getOrDefault("description", ""))
                .build();
        s = symptomRepo.save(s);
        AiAnalysis a = aiService.analyze(s);
        return Map.of("symptom", s, "analysis", a);
    }

    @GetMapping("/patients/{id}/symptoms")
    public List<Symptom> listSymptoms(@PathVariable UUID id) {
        return symptomRepo.findByPatientIdOrderByReportedAtDesc(id);
    }

    @GetMapping("/patients/{id}/analyses")
    public List<AiAnalysis> listAnalyses(@PathVariable UUID id) {
        return aiService.findByPatient(id);
    }

    @PostMapping("/analyses/{id}/review")
    public AiAnalysis review(@PathVariable UUID id, @RequestBody Map<String, String> body) {
        return aiService.review(id, body.getOrDefault("status", "APPROVED"), body.get("notes"));
    }

    // Medical history
    @GetMapping("/patients/{id}/history")
    public List<MedicalHistory> history(@PathVariable UUID id) {
        return historyService.findByPatient(id);
    }

    @PostMapping("/patients/{id}/history/sync")
    public MedicalHistory sync(@PathVariable UUID id, @RequestBody(required = false) Map<String, String> body) {
        String src = body == null ? null : body.get("sourceSystem");
        return historyService.syncFromExternal(id, src);
    }
}
