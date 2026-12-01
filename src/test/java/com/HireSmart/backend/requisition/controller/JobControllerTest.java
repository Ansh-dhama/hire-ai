package com.HireSmart.backend.requisition.controller;

import com.HireSmart.backend.Security.AppUserPrincipal;
import com.HireSmart.backend.identity.entity.AppUser;
import com.HireSmart.backend.identity.enums.Role;
import com.HireSmart.backend.identity.enums.UserStatus;
import com.HireSmart.backend.requisition.dto.AddCompetencyRequest;
import com.HireSmart.backend.requisition.dto.AddJobSkillRequest;
import com.HireSmart.backend.requisition.dto.CreateJobRequest;
import com.HireSmart.backend.requisition.dto.JobCompetencyResponse;
import com.HireSmart.backend.requisition.dto.JobResponse;
import com.HireSmart.backend.requisition.dto.JobSkillResponse;
import com.HireSmart.backend.requisition.dto.UpdateJobRequest;
import com.HireSmart.backend.requisition.enums.CompetencyType;
import com.HireSmart.backend.requisition.enums.JobStatus;
import com.HireSmart.backend.requisition.enums.SkillImportance;
import com.HireSmart.backend.requisition.enums.SkillLevel;
import com.HireSmart.backend.requisition.service.JobService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.oauth2.jwt.Jwt;

import java.time.Instant;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JobControllerTest {

    @Mock
    private JobService jobService;

    @Mock
    private Jwt jwt;

    @InjectMocks
    private JobController jobController;

    private final JobResponse sampleResponse = new JobResponse(
            1L,
            "Dev",
            "Description",
            "Engineering",
            1,
            JobStatus.DRAFT,
            10L,
            Instant.now(),
            Collections.emptyList(),
            Collections.emptyList()
    );

    @Test
    void createJob_withJwtPrincipal() {
        CreateJobRequest request = new CreateJobRequest("Dev", "Description", "Engineering", 1);
        when(jwt.getSubject()).thenReturn("10");
        when(jobService.createJob(request, 10L)).thenReturn(sampleResponse);

        JobResponse response = jobController.createJob(request, jwt);

        assertNotNull(response);
        assertEquals(1L, response.id());
        verify(jobService).createJob(request, 10L);
    }

    @Test
    void createJob_withAppUserPrincipal() {
        CreateJobRequest request = new CreateJobRequest("Dev", "Description", "Engineering", 1);
        AppUser user = new AppUser();
        user.setId(25L);
        user.setEmail("recruiter@hiresmart.com");
        user.setPasswordHash("hash");
        user.setRole(Role.RECRUITER);
        user.setStatus(UserStatus.ACTIVE);

        AppUserPrincipal principal = new AppUserPrincipal(user);
        when(jobService.createJob(request, 25L)).thenReturn(sampleResponse);

        JobResponse response = jobController.createJob(request, principal);

        assertNotNull(response);
        verify(jobService).createJob(request, 25L);
    }

    @Test
    void updateJob_delegatesToService() {
        UpdateJobRequest request = new UpdateJobRequest("Dev", "Description", "Engineering", 1);
        when(jobService.updateJob(1L, request)).thenReturn(sampleResponse);

        JobResponse response = jobController.updateJob(1L, request);

        assertEquals(sampleResponse, response);
    }

    @Test
    void getJob_delegatesToService() {
        when(jobService.getJob(1L)).thenReturn(sampleResponse);

        JobResponse response = jobController.getJob(1L);

        assertEquals(sampleResponse, response);
    }

    @Test
    void addSkill_delegatesToService() {
        AddJobSkillRequest request = new AddJobSkillRequest("Java", SkillImportance.MUST_HAVE, SkillLevel.EXPERT);
        JobSkillResponse skillResponse = new JobSkillResponse(1L, "Java", SkillImportance.MUST_HAVE, true, SkillLevel.EXPERT);
        when(jobService.addSkill(1L, request)).thenReturn(skillResponse);

        JobSkillResponse response = jobController.addSkill(1L, request);

        assertEquals(skillResponse, response);
    }

    @Test
    void addCompetency_delegatesToService() {
        AddCompetencyRequest request = new AddCompetencyRequest(CompetencyType.TECHNICAL_KNOWLEDGE, 50, 8);
        JobCompetencyResponse compResponse = new JobCompetencyResponse(1L, CompetencyType.TECHNICAL_KNOWLEDGE, 50, 8);
        when(jobService.addCompetency(1L, request)).thenReturn(compResponse);

        JobCompetencyResponse response = jobController.addCompetency(1L, request);

        assertEquals(compResponse, response);
    }

    @Test
    void publishJob_delegatesToService() {
        when(jobService.publishJob(1L)).thenReturn(sampleResponse);

        JobResponse response = jobController.publishJob(1L);

        assertEquals(sampleResponse, response);
    }
}
