package com.educonnect.candidature.dto;

import com.educonnect.candidature.entity.Application;

public record CandidatureResponse(Application application, CandidateResponse candidate, JobResponse job) {
}
