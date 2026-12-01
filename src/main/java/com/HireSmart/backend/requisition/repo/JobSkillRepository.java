package com.HireSmart.backend.requisition.repo;

import com.HireSmart.backend.requisition.entity.JobSkill;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface JobSkillRepository extends JpaRepository<JobSkill, Long> {

    List<JobSkill> findByJob_Id(Long jobId);

    boolean existsByJob_IdAndSkillIgnoreCase(Long jobId, String skill);
}
