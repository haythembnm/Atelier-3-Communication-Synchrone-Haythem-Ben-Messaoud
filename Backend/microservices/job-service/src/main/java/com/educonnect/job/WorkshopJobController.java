package com.educonnect.job;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.concurrent.atomic.AtomicBoolean;

@RestController
@RequestMapping("/api/jobs")
public class WorkshopJobController {

    private final AtomicBoolean available = new AtomicBoolean(true);

    @GetMapping("/{id}")
    public JobDto findById(@PathVariable Long id) {
        requireKnownJob(id);
        return new JobDto(1L, "Développeur Java", "Développement de services Spring Boot",
                available.get(), LocalDate.of(2026, 1, 1), new CategoryDto(1L, "Informatique"));
    }

    @PatchMapping("/{id}/availability")
    public JobDto updateAvailability(@PathVariable Long id, @RequestParam boolean available) {
        requireKnownJob(id);
        this.available.set(available);
        return findById(id);
    }

    private void requireKnownJob(Long id) {
        if (id != 1L) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Offre d'emploi introuvable.");
        }
    }

    public record JobDto(
            Long id,
            String name,
            String description,
            boolean available,
            LocalDate date,
            CategoryDto category) {
    }

    public record CategoryDto(Long id, String name) {
    }
}
