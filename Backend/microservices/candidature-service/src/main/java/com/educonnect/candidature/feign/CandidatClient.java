package com.educonnect.candidature.feign;

import com.educonnect.candidature.dto.CandidateResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "candidat-service", fallbackFactory = CandidatClientFallbackFactory.class)
public interface CandidatClient {

    @GetMapping("/mic1/candidates/{id}")
    CandidateResponse findById(@PathVariable("id") Long id);
}
