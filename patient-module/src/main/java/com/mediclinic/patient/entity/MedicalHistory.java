package com.mediclinic.patient.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "medical_history")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class MedicalHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(columnDefinition = "VARCHAR(36)")
    private UUID id;

    @Column(nullable = false, columnDefinition = "VARCHAR(36)")
    private UUID patientId;

    @Column(length = 120)
    private String sourceSystem;

    @Column(length = 120)
    private String externalRecordId;

    @Column(columnDefinition = "TEXT")
    private String summary;

    @Column(columnDefinition = "TEXT")
    private String diagnoses;

    @Column(columnDefinition = "TEXT")
    private String medications;

    @Column(nullable = false)
    private LocalDateTime syncedAt;

    @PrePersist
    void onCreate() { syncedAt = LocalDateTime.now(); }
}
