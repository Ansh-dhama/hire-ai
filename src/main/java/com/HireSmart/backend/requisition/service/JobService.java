package com.HireSmart.backend.requisition.service;

import com.HireSmart.backend.requisition.dto.AddCompetencyRequest;
import com.HireSmart.backend.requisition.dto.AddJobSkillRequest;
import com.HireSmart.backend.requisition.dto.CreateJobRequest;
import com.HireSmart.backend.requisition.dto.JobCompetencyResponse;
import com.HireSmart.backend.requisition.dto.JobResponse;
import com.HireSmart.backend.requisition.dto.JobSkillResponse;
import com.HireSmart.backend.requisition.dto.UpdateJobRequest;

public interface JobService {

    JobResponse createJob(CreateJobRequest request, Long recruiterId);

    JobResponse updateJob(Long jobId, UpdateJobRequest request);

    JobResponse getJob(Long jobId);

    JobSkillResponse addSkill(Long jobId, AddJobSkillRequest request);

    JobCompetencyResponse addCompetency(Long jobId, AddCompetencyRequest request);

    JobResponse publishJob(Long jobId);
}
