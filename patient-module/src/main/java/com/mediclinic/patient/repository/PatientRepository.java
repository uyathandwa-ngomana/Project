package com.mediclinic.patient.repository;

import com.mediclinic.patient.entity.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface PatientRepository extends JpaRepository<Patient, UUID> {}
