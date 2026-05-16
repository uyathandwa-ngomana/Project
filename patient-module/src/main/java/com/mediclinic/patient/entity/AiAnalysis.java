package com.mediclinic.patient.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "ai_analyses")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AiAnalysis {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(columnDefinition = "VARCHAR(36)")
    private UUID id;

    @Column(nullable = false, columnDefinition = "VARCHAR(36)")
    private UUID symptomId;

    @Column(nullable = false, columnDefinition = "VARCHAR(36)")
    private UUID patientId;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String predictedConditions;

    @Column(nullable = false)
    private Double confidenceScore;

    @Column(length = 30, nullable = false)
    private String reviewStatus;

    @Column(columnDefinition = "TEXT")
    private String doctorNotes;

    @Column(nullable = false, updatable = false)
    private LocalDateTime analyzedAt;

    private LocalDateTime reviewedAt;

    @PrePersist
    void onCreate() {
        analyzedAt = LocalDateTime.now();
        if (reviewStatus == null) reviewStatus = "PENDING";
    }
}
