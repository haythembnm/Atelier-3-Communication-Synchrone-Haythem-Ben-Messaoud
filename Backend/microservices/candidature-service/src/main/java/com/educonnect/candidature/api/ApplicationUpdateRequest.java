package com.educonnect.candidature.api;

import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record ApplicationUpdateRequest(
        @Size(min = 1) String motivation,
        LocalDate applicationDate) {
}
