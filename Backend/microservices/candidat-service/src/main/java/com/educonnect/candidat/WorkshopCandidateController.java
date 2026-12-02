package com.educonnect.candidat;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/mic1/candidates")
public class WorkshopCandidateController {

    @GetMapping("/{id}")
    public CandidateDto findById(@PathVariable Long id) {
        if (id != 1L) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Candidat introuvable.");
        }
        return new CandidateDto(
                1L,
                "Badia",
                "Abouhdid",
                "badia@example.com",
                new AddressDto(
                        1L, "Avenue Habib Bourguiba", "12B", "1001", 1L));
    }

    public record CandidateDto(Long id, String firstname, String lastname, String email, AddressDto address) {
    }

    public record AddressDto(Long id, String street, String houseNumber, String zipCode, Long candidateId) {
    }
}
