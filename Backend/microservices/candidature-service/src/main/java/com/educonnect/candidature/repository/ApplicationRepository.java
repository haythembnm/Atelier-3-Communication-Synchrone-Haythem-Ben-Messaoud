package com.educonnect.candidature.repository;

import com.educonnect.candidature.entity.Application;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ApplicationRepository extends JpaRepository<Application, Long> {

    boolean existsByCandidateIdAndJobId(Long candidateId, Long jobId);

    List<Application> findByCandidateId(Long candidateId);

    List<Application> findByJobId(Long jobId);

    List<Application> findByCandidateIdAndJobId(Long candidateId, Long jobId);

    Optional<Application> findByIdAndCandidateId(Long id, Long candidateId);
}
