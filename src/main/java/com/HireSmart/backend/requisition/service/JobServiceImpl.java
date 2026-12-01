package com.HireSmart.backend.requisition.service;

import com.HireSmart.backend.requisition.dto.AddCompetencyRequest;
import com.HireSmart.backend.requisition.dto.AddJobSkillRequest;
import com.HireSmart.backend.requisition.dto.CreateJobRequest;
import com.HireSmart.backend.requisition.dto.JobCompetencyResponse;
import com.HireSmart.backend.requisition.dto.JobResponse;
import com.HireSmart.backend.requisition.dto.JobSkillResponse;
import com.HireSmart.backend.requisition.dto.UpdateJobRequest;
import com.HireSmart.backend.requisition.entity.JobCompetency;
import com.HireSmart.backend.requisition.entity.JobRequisition;
import com.HireSmart.backend.requisition.entity.JobSkill;
import com.HireSmart.backend.requisition.enums.JobStatus;
import com.HireSmart.backend.requisition.enums.SkillImportance;
import com.HireSmart.backend.requisition.exception.DuplicateResourceException;
import com.HireSmart.backend.requisition.exception.InvalidJobStateException;
import com.HireSmart.backend.requisition.exception.JobNotFoundException;
import com.HireSmart.backend.requisition.repo.JobCompetencyRepository;
import com.HireSmart.backend.requisition.repo.JobRepository;
import com.HireSmart.backend.requisition.repo.JobSkillRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class JobServiceImpl implements JobService {

    private final JobRepository jobRepository;
    private final JobSkillRepository skillRepository;
    private final JobCompetencyRepository competencyRepository;

    @Override
    public JobResponse createJob(CreateJobRequest request, Long recruiterId) {
        JobRequisition job = JobRequisition.builder()
                .title(request.title().trim())
                .description(request.description().trim())
                .department(request.department().trim())
                .vacancyCount(request.vacancyCount())
                .status(JobStatus.DRAFT)
                .createdBy(recruiterId)
                .build();

        return toResponse(jobRepository.save(job));
    }

    @Override
    public JobResponse updateJob(Long jobId, UpdateJobRequest request) {
        JobRequisition job = getJobEntity(jobId);
        validateEditable(job);

        job.setTitle(request.title().trim());
        job.setDescription(request.description().trim());
        job.setDepartment(request.department().trim());
        job.setVacancyCount(request.vacancyCount());

        return toResponse(job);
    }

    @Override
    @Transactional(readOnly = true)
    public JobResponse getJob(Long jobId) {
        return toResponse(getJobEntity(jobId));
    }

    @Override
    public JobSkillResponse addSkill(Long jobId, AddJobSkillRequest request) {
        JobRequisition job = getJobEntity(jobId);
        validateEditable(job);

        String skillName = request.skill().trim();
        if (skillRepository.existsByJob_IdAndSkillIgnoreCase(jobId, skillName)) {
            throw new DuplicateResourceException("Skill already exists for job: " + skillName);
        }

        boolean mustHave = request.importance() == SkillImportance.MUST_HAVE;
        JobSkill skill = JobSkill.builder()
                .job(job)
                .skill(skillName)
                .importance(request.importance())
                .mustHave(mustHave)
                .minimumLevel(request.minimumLevel())
                .build();

        return toSkillResponse(skillRepository.save(skill));
    }

    @Override
    public JobCompetencyResponse addCompetency(Long jobId, AddCompetencyRequest request) {
        JobRequisition job = getJobEntity(jobId);
        validateEditable(job);

        if (competencyRepository.existsByJob_IdAndCompetencyType(jobId, request.competencyType())) {
            throw new DuplicateResourceException("Competency already exists: " + request.competencyType());
        }

        int existingWeight = competencyRepository.findByJob_Id(jobId).stream()
                .mapToInt(JobCompetency::getWeight)
                .sum();
        int newTotalWeight = existingWeight + request.weight();

        if (newTotalWeight > 100) {
            throw new InvalidJobStateException(
                    "Competency weight cannot exceed 100. Current weight = " + existingWeight
                            + ", attempted total = " + newTotalWeight
            );
        }

        JobCompetency competency = JobCompetency.builder()
                .job(job)
                .competencyType(request.competencyType())
                .weight(request.weight())
                .minimumScore(request.minimumScore())
                .build();

        return toCompetencyResponse(competencyRepository.save(competency));
    }

    @Override
    public JobResponse publishJob(Long jobId) {
        JobRequisition job = getJobEntity(jobId);

        if (job.getStatus() != JobStatus.DRAFT) {
            throw new InvalidJobStateException("Only DRAFT jobs can be published.");
        }

        validateBeforePublish(job);
        job.setStatus(JobStatus.OPEN);

        return toResponse(job);
    }

    private void validateBeforePublish(JobRequisition job) {
        if (job.getTitle() == null || job.getTitle().isBlank()) {
            throw new InvalidJobStateException("Job title is required.");
        }
        if (job.getDescription() == null || job.getDescription().isBlank()) {
            throw new InvalidJobStateException("Job description is required.");
        }
        if (job.getDepartment() == null || job.getDepartment().isBlank()) {
            throw new InvalidJobStateException("Department is required.");
        }
        if (job.getVacancyCount() == null || job.getVacancyCount() <= 0) {
            throw new InvalidJobStateException("Vacancy count must be greater than zero.");
        }

        List<JobSkill> skills = skillRepository.findByJob_Id(job.getId());
        if (skills.isEmpty()) {
            throw new InvalidJobStateException("At least one skill must be added.");
        }

        boolean hasMandatorySkill = skills.stream().anyMatch(JobSkill::getMustHave);
        if (!hasMandatorySkill) {
            throw new InvalidJobStateException("At least one MUST_HAVE skill is required.");
        }

        List<JobCompetency> competencies = competencyRepository.findByJob_Id(job.getId());
        if (competencies.isEmpty()) {
            throw new InvalidJobStateException("At least one competency is required.");
        }

        int totalWeight = competencies.stream().mapToInt(JobCompetency::getWeight).sum();
        if (totalWeight != 100) {
            throw new InvalidJobStateException(
                    "Competency weights must total 100. Current total = " + totalWeight
            );
        }
    }

    private void validateEditable(JobRequisition job) {
        if (job.getStatus() != JobStatus.DRAFT) {
            throw new InvalidJobStateException(
                    "Only DRAFT jobs can be modified. Current status = " + job.getStatus()
            );
        }
    }

    private JobRequisition getJobEntity(Long jobId) {
        return jobRepository.findById(jobId)
                .orElseThrow(() -> new JobNotFoundException("Job not found with id: " + jobId));
    }

    private JobResponse toResponse(JobRequisition job) {
        List<JobSkillResponse> skills = skillRepository.findByJob_Id(job.getId()).stream()
                .map(this::toSkillResponse)
                .toList();

        List<JobCompetencyResponse> competencies = competencyRepository.findByJob_Id(job.getId()).stream()
                .map(this::toCompetencyResponse)
                .toList();

        return new JobResponse(
                job.getId(),
                job.getTitle(),
                job.getDescription(),
                job.getDepartment(),
                job.getVacancyCount(),
                job.getStatus(),
                job.getCreatedBy(),
                job.getCreatedAt(),
                skills,
                competencies
        );
    }

    private JobSkillResponse toSkillResponse(JobSkill skill) {
        return new JobSkillResponse(
                skill.getId(),
                skill.getSkill(),
                skill.getImportance(),
                skill.getMustHave(),
                skill.getMinimumLevel()
        );
    }

    private JobCompetencyResponse toCompetencyResponse(JobCompetency competency) {
        return new JobCompetencyResponse(
                competency.getId(),
                competency.getCompetencyType(),
                competency.getWeight(),
                competency.getMinimumScore()
        );
    }
}
