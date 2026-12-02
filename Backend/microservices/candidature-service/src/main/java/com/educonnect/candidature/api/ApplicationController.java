package com.educonnect.candidature.api;

import com.educonnect.candidature.dto.CandidateResponse;
import com.educonnect.candidature.dto.CandidatureResponse;
import com.educonnect.candidature.entity.Application;
import com.educonnect.candidature.metier.ApplicationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/mic3/candidature")
public class ApplicationController {

    private final ApplicationService applicationService;

    public ApplicationController(ApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    @GetMapping("/candidat/{id}")
    public CandidateResponse getCandidate(@PathVariable Long id) {
        return applicationService.findCandidate(id);
    }

    @GetMapping("/applications")
    public List<Application> findAll(
            @RequestParam(required = false) Long candidateId,
            @RequestParam(required = false) Long jobId) {
        return applicationService.findAll(candidateId, jobId);
    }

    @GetMapping("/applications/{id}")
    public CandidatureResponse findById(@PathVariable Long id) {
        return applicationService.findCandidature(id);
    }

    @PostMapping("/applications")
    public ResponseEntity<Application> create(@Valid @RequestBody ApplicationCreateRequest request) {
        Application application = applicationService.create(request);
        return ResponseEntity.created(URI.create("/mic3/candidature/applications/" + application.getId()))
                .body(application);
    }

    @PutMapping("/applications/{id}")
    public Application update(
            @PathVariable Long id,
            @Valid @RequestBody ApplicationUpdateRequest request) {
        return applicationService.update(id, request);
    }

    @DeleteMapping("/applications/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        applicationService.delete(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
