package com.educonnect.candidature.dto;

public record CandidateResponse(Long id, String firstname, String lastname, String email, AddressDto address) {
}
