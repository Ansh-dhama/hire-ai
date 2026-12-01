package com.HireSmart.backend.requisition.entity;

import com.HireSmart.backend.requisition.enums.CompetencyType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "job_competencies", uniqueConstraints = {
        @UniqueConstraint(name = "uk_job_competency", columnNames = {"job_id", "competency_type"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobCompetency {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "job_id", nullable = false)
    private JobRequisition job;

    @Enumerated(EnumType.STRING)
    @Column(name = "competency_type", nullable = false)
    private CompetencyType competencyType;

    @Column(nullable = false)
    private Integer weight;

    @Column(nullable = false)
    private Integer minimumScore;
}
