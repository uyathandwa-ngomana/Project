-- MySQL schema for Patient Profile & Symptoms module
CREATE DATABASE IF NOT EXISTS mediclinic
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE mediclinic;

CREATE TABLE IF NOT EXISTS patients (
  id VARCHAR(36) PRIMARY KEY,
  full_name VARCHAR(120) NOT NULL,
  dob DATE,
  gender VARCHAR(20),
  address VARCHAR(255),
  allergies TEXT,
  phone VARCHAR(30),
  email VARCHAR(120),
  created_at DATETIME NOT NULL,
  updated_at DATETIME
);

CREATE TABLE IF NOT EXISTS symptoms (
  id VARCHAR(36) PRIMARY KEY,
  patient_id VARCHAR(36) NOT NULL,
  description TEXT NOT NULL,
  reported_at DATETIME NOT NULL,
  INDEX idx_symptoms_patient (patient_id),
  CONSTRAINT fk_symptoms_patient FOREIGN KEY (patient_id) REFERENCES patients(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS ai_analyses (
  id VARCHAR(36) PRIMARY KEY,
  symptom_id VARCHAR(36) NOT NULL,
  patient_id VARCHAR(36) NOT NULL,
  predicted_conditions TEXT NOT NULL,
  confidence_score DOUBLE NOT NULL,
  review_status VARCHAR(30) NOT NULL,
  doctor_notes TEXT,
  analyzed_at DATETIME NOT NULL,
  reviewed_at DATETIME,
  INDEX idx_analyses_patient (patient_id),
  CONSTRAINT fk_analyses_symptom FOREIGN KEY (symptom_id) REFERENCES symptoms(id) ON DELETE CASCADE,
  CONSTRAINT fk_analyses_patient FOREIGN KEY (patient_id) REFERENCES patients(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS medical_history (
  id VARCHAR(36) PRIMARY KEY,
  patient_id VARCHAR(36) NOT NULL,
  source_system VARCHAR(120),
  external_record_id VARCHAR(120),
  summary TEXT,
  diagnoses TEXT,
  medications TEXT,
  synced_at DATETIME NOT NULL,
  INDEX idx_history_patient (patient_id),
  CONSTRAINT fk_history_patient FOREIGN KEY (patient_id) REFERENCES patients(id) ON DELETE CASCADE
);
