package com.mediclinic.patient.service;

import com.mediclinic.patient.entity.Patient;
import com.mediclinic.patient.repository.PatientRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class PatientService {
    private final PatientRepository repo;

    public PatientService(PatientRepository repo) { this.repo = repo; }

    public List<Patient> findAll() { return repo.findAll(); }

    public Patient findById(UUID id) {
        return repo.findById(id).orElseThrow(() -> new RuntimeException("Patient not found: " + id));
    }

    public Patient create(Patient p) { p.setId(null); return repo.save(p); }

    public Patient update(UUID id, Patient p) {
        Patient existing = findById(id);
        existing.setFullName(p.getFullName());
        existing.setDob(p.getDob());
        existing.setGender(p.getGender());
        existing.setAddress(p.getAddress());
        existing.setAllergies(p.getAllergies());
        existing.setPhone(p.getPhone());
        existing.setEmail(p.getEmail());
        return repo.save(existing);
    }

    public void delete(UUID id) { repo.deleteById(id); }
}
