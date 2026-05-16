package com.mediclinic.patient.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "symptoms")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Symptom {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(columnDefinition = "VARCHAR(36)")
    private UUID id;

    @Column(nullable = false, columnDefinition = "VARCHAR(36)")
    private UUID patientId;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false, updatable = false)
    private LocalDateTime reportedAt;

    @PrePersist
    void onCreate() { reportedAt = LocalDateTime.now(); }
}
