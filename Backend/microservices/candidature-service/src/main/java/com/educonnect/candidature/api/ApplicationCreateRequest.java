package com.educonnect.candidature.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record ApplicationCreateRequest(
        @NotNull Long candidateId,
        @NotNull Long jobId,
        @NotBlank String motivation,
        LocalDate applicationDate) {
}
