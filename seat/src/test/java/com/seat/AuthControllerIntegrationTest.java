package com.seat;

import com.seat.dto.request.LoginRequest;
import com.seat.dto.response.LoginResponse;
import com.seat.entity.Batch;
import com.seat.entity.Employee;
import com.seat.repository.BatchRepository;
import com.seat.repository.EmployeeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.boot.web.server.LocalServerPort;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.client.RestTemplate;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class AuthControllerIntegrationTest {

    @LocalServerPort
    private int port;

    private RestTemplate restTemplate;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private BatchRepository batchRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        restTemplate = new RestTemplateBuilder().rootUri("http://localhost:" + port).build();
        // ensure there is at least one batch for employee
        Batch batch = batchRepository.findByBatchName(Batch.BatchName.A)
                .orElseGet(() -> batchRepository.save(Batch.builder()
                        .batchName(Batch.BatchName.A)
                        .description("test batch")
                        .build()));

        // create a test user if not present
        if (!employeeRepository.existsByEmail("user@test.com")) {
            Employee e = Employee.builder()
                    .email("user@test.com")
                    .passwordHash(passwordEncoder.encode("password123"))
                    .fullName("Test User")
                    .employeeId("EMP-TEST")
                    .batch(batch)
                    .isAdmin(false)
                    .build();
            employeeRepository.save(e);
        }
    }

    @Test
    void loginShouldReturnTokenAndUserInfo_whenCredentialsValid() {
        LoginRequest request = LoginRequest.builder()
                .email("user@test.com")
                .password("password123")
                .build();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<LoginRequest> entity = new HttpEntity<>(request, headers);

        ResponseEntity<LoginResponse> resp = restTemplate.postForEntity(
                "/auth/login", entity, LoginResponse.class);

        assertThat(resp.getStatusCode().is2xxSuccessful()).isTrue();
        LoginResponse body = resp.getBody();
        assertThat(body).isNotNull();
        assertThat(body.getAccessToken()).isNotBlank();
        assertThat(body.getUser()).isNotNull();
        assertThat(body.getUser().getEmail()).isEqualTo("user@test.com");
    }

    @Test
    void loginShouldFail_whenCredentialsInvalid() {
        LoginRequest request = LoginRequest.builder()
                .email("user@test.com")
                .password("wrongpass")
                .build();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<LoginRequest> entity = new HttpEntity<>(request, headers);

        ResponseEntity<String> resp = restTemplate.postForEntity(
                "/auth/login", entity, String.class);
        assertThat(resp.getStatusCode().is4xxClientError()).isTrue();
    }
}
