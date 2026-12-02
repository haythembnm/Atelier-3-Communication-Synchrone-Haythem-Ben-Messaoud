package com.educonnect.candidature.metier;

import com.educonnect.candidature.api.ApplicationCreateRequest;
import com.educonnect.candidature.dto.CandidatureResponse;
import com.educonnect.candidature.api.ApplicationUpdateRequest;
import com.educonnect.candidature.dto.CandidateResponse;
import com.educonnect.candidature.dto.JobResponse;
import com.educonnect.candidature.entity.Application;
import com.educonnect.candidature.feign.CandidatClient;
import com.educonnect.candidature.feign.JobClient;
import com.educonnect.candidature.repository.ApplicationRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

@Service
public class ApplicationService {

    private final ApplicationRepository repository;
    private final CandidatClient candidatClient;
    private final JobClient jobClient;
    private final Clock clock;

    @Autowired
    public ApplicationService(
            ApplicationRepository repository,
            CandidatClient candidatClient,
            JobClient jobClient) {
        this(repository, candidatClient, jobClient, Clock.systemDefaultZone());
    }

    ApplicationService(
            ApplicationRepository repository,
            CandidatClient candidatClient,
            JobClient jobClient,
            Clock clock) {
        this.repository = repository;
        this.candidatClient = candidatClient;
        this.jobClient = jobClient;
        this.clock = clock;
    }

    public List<Application> findAll(Long candidateId, Long jobId) {
        if (candidateId != null && jobId != null) {
            return repository.findByCandidateIdAndJobId(candidateId, jobId);
        }
        if (candidateId != null) {
            return repository.findByCandidateId(candidateId);
        }
        if (jobId != null) {
            return repository.findByJobId(jobId);
        }
        return repository.findAll();
    }

    public CandidatureResponse findCandidature(Long id) {
        Application application = findById(id);
        CandidateResponse candidate = candidatClient.findById(application.getCandidateId());
        JobResponse job = jobClient.findById(application.getJobId());
        return new CandidatureResponse(application, candidate, job);
    }

    public Application create(ApplicationCreateRequest request) {
        LocalDate applicationDate = request.applicationDate() == null
                ? LocalDate.now(clock)
                : request.applicationDate();
        validateDate(applicationDate);
        candidatClient.findById(request.candidateId());
        JobResponse job = jobClient.findById(request.jobId());
        if (!job.available()) {
            throw new ApplicationConflictException("Cette offre d'emploi n'est plus disponible.");
        }
        if (repository.existsByCandidateIdAndJobId(request.candidateId(), request.jobId())) {
            throw new ApplicationConflictException("Ce candidat a déjà postulé à cette offre.");
        }

        try {
            return repository.save(new Application(
                    request.candidateId(), request.jobId(), request.motivation().trim(), applicationDate));
        } catch (DataIntegrityViolationException exception) {
            throw new ApplicationConflictException("Ce candidat a déjà postulé à cette offre.");
        }
    }

    public Application update(Long id, ApplicationUpdateRequest request) {
        if (request.motivation() == null && request.applicationDate() == null) {
            throw new InvalidApplicationException("La motivation ou la date doit être fournie.");
        }
        if (request.motivation() != null && request.motivation().isBlank()) {
            throw new InvalidApplicationException("La motivation ne peut pas être vide.");
        }
        if (request.applicationDate() != null) {
            validateDate(request.applicationDate());
        }

        Application application = findById(id);
        application.update(
                request.motivation() == null ? null : request.motivation().trim(),
                request.applicationDate());
        return repository.save(application);
    }

    public void delete(Long id) {
        repository.delete(findById(id));
    }

    public CandidateResponse findCandidate(Long id) {
        return candidatClient.findById(id);
    }

    private Application findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ApplicationNotFoundException("Candidature introuvable."));
    }

    private void validateDate(LocalDate date) {
        if (date.isAfter(LocalDate.now(clock))) {
            throw new InvalidApplicationException("La date de candidature ne peut pas être dans le futur.");
        }
    }
}
