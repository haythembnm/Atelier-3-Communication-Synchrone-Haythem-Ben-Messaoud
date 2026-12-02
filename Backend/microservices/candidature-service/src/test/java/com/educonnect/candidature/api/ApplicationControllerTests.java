package com.educonnect.candidature.api;

import com.educonnect.candidature.dto.AddressDto;
import com.educonnect.candidature.dto.CandidateResponse;
import com.educonnect.candidature.dto.CategoryResponse;
import com.educonnect.candidature.dto.JobResponse;
import com.educonnect.candidature.entity.Application;
import com.educonnect.candidature.feign.CandidatClient;
import com.educonnect.candidature.feign.JobClient;
import com.educonnect.candidature.repository.ApplicationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "eureka.client.enabled=false",
        "spring.cloud.openfeign.circuitbreaker.enabled=false"
})
@AutoConfigureMockMvc
class ApplicationControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ApplicationRepository repository;

    @MockitoBean
    private CandidatClient candidatClient;

    @MockitoBean
    private JobClient jobClient;

    @BeforeEach
    void setUp() {
        repository.deleteAll();
        given(candidatClient.findById(1L)).willReturn(new CandidateResponse(
                1L, "Badia", "Abouhdid", "badia@example.com",
                new AddressDto(1L, "Avenue Habib Bourguiba", "12B", "1001", 1L)));
        given(jobClient.findById(1L)).willReturn(new JobResponse(
                1L, "Développeur Java", "Spring Boot", true, LocalDate.now(),
                new CategoryResponse(1L, "Informatique")));
    }

    @Test
    void createsApplicationAndRejectsDuplicate() throws Exception {
        String request = """
                {"candidateId":1,"jobId":1,"motivation":"Je souhaite postuler"}
                """;

        mockMvc.perform(post("/mic3/candidature/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.candidateId").value(1))
                .andExpect(jsonPath("$.jobId").value(1));

        mockMvc.perform(post("/mic3/candidature/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isConflict());
    }

    @Test
    void rejectsUnavailableJobAndFutureApplicationDate() throws Exception {
        given(jobClient.findById(1L)).willReturn(new JobResponse(
                1L, "Développeur Java", "Spring Boot", false, LocalDate.now(),
                new CategoryResponse(1L, "Informatique")));
        mockMvc.perform(post("/mic3/candidature/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"candidateId":1,"jobId":1,"motivation":"Postuler"}
                                """))
                .andExpect(status().isConflict());

        mockMvc.perform(post("/mic3/candidature/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"candidateId":1,"jobId":1,"motivation":"Postuler","applicationDate":"2999-01-01"}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rejectsMissingMotivation() throws Exception {
        mockMvc.perform(post("/mic3/candidature/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"candidateId":1,"jobId":1,"motivation":" "}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void returnsCandidatureWithCandidateAddressAndJobCategory() throws Exception {
        Application application = repository.save(new Application(
                1L, 1L, "Je souhaite postuler", LocalDate.now()));

        mockMvc.perform(get("/mic3/candidature/applications/{id}", application.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.application.candidateId").value(1))
                .andExpect(jsonPath("$.candidate.address.street").value("Avenue Habib Bourguiba"))
                .andExpect(jsonPath("$.job.category.name").value("Informatique"));
    }
}
