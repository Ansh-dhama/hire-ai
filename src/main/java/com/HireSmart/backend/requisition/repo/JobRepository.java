package com.HireSmart.backend.requisition.repo;

import com.HireSmart.backend.requisition.entity.JobRequisition;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JobRepository extends JpaRepository<JobRequisition, Long> {
}
