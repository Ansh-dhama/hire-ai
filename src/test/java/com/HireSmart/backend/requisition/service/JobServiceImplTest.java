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
import com.HireSmart.backend.requisition.enums.CompetencyType;
import com.HireSmart.backend.requisition.enums.JobStatus;
import com.HireSmart.backend.requisition.enums.SkillImportance;
import com.HireSmart.backend.requisition.enums.SkillLevel;
import com.HireSmart.backend.requisition.exception.DuplicateResourceException;
import com.HireSmart.backend.requisition.exception.InvalidJobStateException;
import com.HireSmart.backend.requisition.exception.JobNotFoundException;
import com.HireSmart.backend.requisition.repo.JobCompetencyRepository;
import com.HireSmart.backend.requisition.repo.JobRepository;
import com.HireSmart.backend.requisition.repo.JobSkillRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JobServiceImplTest {

    @Mock
    private JobRepository jobRepository;

    @Mock
    private JobSkillRepository skillRepository;

    @Mock
    private JobCompetencyRepository competencyRepository;

    @InjectMocks
    private JobServiceImpl jobService;

    private JobRequisition draftJob;

    @BeforeEach
    void setUp() {
        draftJob = JobRequisition.builder()
                .id(1L)
                .title("Software Engineer")
                .description("Build services")
                .department("Engineering")
                .vacancyCount(2)
                .status(JobStatus.DRAFT)
                .createdBy(10L)
                .createdAt(Instant.now())
                .build();
    }

    @Test
    void createJob_success() {
        CreateJobRequest request = new CreateJobRequest("Backend Dev", "Spring Boot work", "Tech", 1);
        when(jobRepository.save(any(JobRequisition.class))).thenReturn(draftJob);
        when(skillRepository.findByJob_Id(draftJob.getId())).thenReturn(Collections.emptyList());
        when(competencyRepository.findByJob_Id(draftJob.getId())).thenReturn(Collections.emptyList());

        JobResponse response = jobService.createJob(request, 10L);

        assertNotNull(response);
        assertEquals(draftJob.getId(), response.id());
        verify(jobRepository).save(any(JobRequisition.class));
    }

    @Test
    void getJob_found() {
        when(jobRepository.findById(1L)).thenReturn(Optional.of(draftJob));
        when(skillRepository.findByJob_Id(1L)).thenReturn(Collections.emptyList());
        when(competencyRepository.findByJob_Id(1L)).thenReturn(Collections.emptyList());

        JobResponse response = jobService.getJob(1L);

        assertEquals("Software Engineer", response.title());
    }

    @Test
    void getJob_notFound() {
        when(jobRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(JobNotFoundException.class, () -> jobService.getJob(99L));
    }

    @Test
    void updateJob_success() {
        when(jobRepository.findById(1L)).thenReturn(Optional.of(draftJob));
        when(skillRepository.findByJob_Id(1L)).thenReturn(Collections.emptyList());
        when(competencyRepository.findByJob_Id(1L)).thenReturn(Collections.emptyList());

        UpdateJobRequest request = new UpdateJobRequest("Senior Dev", "Updated desc", "Product", 3);
        JobResponse response = jobService.updateJob(1L, request);

        assertEquals("Senior Dev", response.title());
        assertEquals(3, response.vacancyCount());
    }

    @Test
    void updateJob_failsWhenNotDraft() {
        draftJob.setStatus(JobStatus.OPEN);
        when(jobRepository.findById(1L)).thenReturn(Optional.of(draftJob));

        UpdateJobRequest request = new UpdateJobRequest("Senior Dev", "Updated desc", "Product", 3);
        assertThrows(InvalidJobStateException.class, () -> jobService.updateJob(1L, request));
    }

    @Test
    void addSkill_success() {
        when(jobRepository.findById(1L)).thenReturn(Optional.of(draftJob));
        when(skillRepository.existsByJob_IdAndSkillIgnoreCase(1L, "Java")).thenReturn(false);

        JobSkill skill = JobSkill.builder()
                .id(5L)
                .job(draftJob)
                .skill("Java")
                .importance(SkillImportance.MUST_HAVE)
                .mustHave(true)
                .minimumLevel(SkillLevel.ADVANCED)
                .build();
        when(skillRepository.save(any(JobSkill.class))).thenReturn(skill);

        AddJobSkillRequest request = new AddJobSkillRequest("Java", SkillImportance.MUST_HAVE, SkillLevel.ADVANCED);
        JobSkillResponse response = jobService.addSkill(1L, request);

        assertNotNull(response);
        assertEquals("Java", response.skill());
        assertTrue(response.mustHave());
    }

    @Test
    void addSkill_duplicateThrows() {
        when(jobRepository.findById(1L)).thenReturn(Optional.of(draftJob));
        when(skillRepository.existsByJob_IdAndSkillIgnoreCase(1L, "Java")).thenReturn(true);

        AddJobSkillRequest request = new AddJobSkillRequest("Java", SkillImportance.MUST_HAVE, SkillLevel.ADVANCED);
        assertThrows(DuplicateResourceException.class, () -> jobService.addSkill(1L, request));
    }

    @Test
    void addCompetency_weightExceededThrows() {
        when(jobRepository.findById(1L)).thenReturn(Optional.of(draftJob));
        when(competencyRepository.existsByJob_IdAndCompetencyType(1L, CompetencyType.TECHNICAL_KNOWLEDGE)).thenReturn(false);

        JobCompetency existing = JobCompetency.builder().weight(60).build();
        when(competencyRepository.findByJob_Id(1L)).thenReturn(List.of(existing));

        AddCompetencyRequest request = new AddCompetencyRequest(CompetencyType.TECHNICAL_KNOWLEDGE, 50, 7);
        assertThrows(InvalidJobStateException.class, () -> jobService.addCompetency(1L, request));
    }

    @Test
    void publishJob_success() {
        when(jobRepository.findById(1L)).thenReturn(Optional.of(draftJob));

        JobSkill mandatorySkill = JobSkill.builder()
                .id(1L)
                .skill("Java")
                .mustHave(true)
                .importance(SkillImportance.MUST_HAVE)
                .minimumLevel(SkillLevel.ADVANCED)
                .build();
        when(skillRepository.findByJob_Id(1L)).thenReturn(List.of(mandatorySkill));

        JobCompetency comp = JobCompetency.builder()
                .id(1L)
                .competencyType(CompetencyType.TECHNICAL_KNOWLEDGE)
                .weight(100)
                .minimumScore(8)
                .build();
        when(competencyRepository.findByJob_Id(1L)).thenReturn(List.of(comp));

        JobResponse response = jobService.publishJob(1L);

        assertEquals(JobStatus.OPEN, response.status());
    }
}
