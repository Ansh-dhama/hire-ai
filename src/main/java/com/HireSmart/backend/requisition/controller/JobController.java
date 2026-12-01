package com.HireSmart.backend.requisition.controller;

import com.HireSmart.backend.Security.AppUserPrincipal;
import com.HireSmart.backend.requisition.dto.AddCompetencyRequest;
import com.HireSmart.backend.requisition.dto.AddJobSkillRequest;
import com.HireSmart.backend.requisition.dto.CreateJobRequest;
import com.HireSmart.backend.requisition.dto.JobCompetencyResponse;
import com.HireSmart.backend.requisition.dto.JobResponse;
import com.HireSmart.backend.requisition.dto.JobSkillResponse;
import com.HireSmart.backend.requisition.dto.UpdateJobRequest;
import com.HireSmart.backend.requisition.service.JobService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/jobs")
@RequiredArgsConstructor
public class JobController {

    private final JobService jobService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('RECRUITER','ADMIN')")
    public JobResponse createJob(
            @Valid @RequestBody CreateJobRequest request,
            @AuthenticationPrincipal Object principal
    ) {
        Long recruiterId = resolveRecruiterId(principal);
        return jobService.createJob(request, recruiterId);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('RECRUITER','ADMIN')")
    public JobResponse updateJob(
            @PathVariable Long id,
            @Valid @RequestBody UpdateJobRequest request
    ) {
        return jobService.updateJob(id, request);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('RECRUITER','HIRING_MANAGER','SENIOR_MANAGER','ADMIN','AUDITOR')")
    public JobResponse getJob(@PathVariable Long id) {
        return jobService.getJob(id);
    }

    @PostMapping("/{id}/skills")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('RECRUITER','ADMIN')")
    public JobSkillResponse addSkill(
            @PathVariable Long id,
            @Valid @RequestBody AddJobSkillRequest request
    ) {
        return jobService.addSkill(id, request);
    }

    @PostMapping("/{id}/competencies")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('RECRUITER','ADMIN')")
    public JobCompetencyResponse addCompetency(
            @PathVariable Long id,
            @Valid @RequestBody AddCompetencyRequest request
    ) {
        return jobService.addCompetency(id, request);
    }

    @PostMapping("/{id}/publish")
    @PreAuthorize("hasAnyRole('RECRUITER','ADMIN')")
    public JobResponse publishJob(@PathVariable Long id) {
        return jobService.publishJob(id);
    }

    private Long resolveRecruiterId(Object principal) {
        if (principal instanceof Jwt jwt) {
            return Long.parseLong(jwt.getSubject());
        }
        if (principal instanceof AppUserPrincipal user) {
            return user.getUserId();
        }
        throw new IllegalStateException("Unable to resolve authenticated user from principal");
    }
}
