package com.HireSmart.backend.requisition.repo;

import com.HireSmart.backend.requisition.entity.JobCompetency;
import com.HireSmart.backend.requisition.enums.CompetencyType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface JobCompetencyRepository extends JpaRepository<JobCompetency, Long> {

    List<JobCompetency> findByJob_Id(Long jobId);

    boolean existsByJob_IdAndCompetencyType(Long jobId, CompetencyType competencyType);
}
