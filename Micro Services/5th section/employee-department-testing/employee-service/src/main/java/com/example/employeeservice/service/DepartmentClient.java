package com.example.employeeservice.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

/** Calls department-service. Kept as a separate class so tests can mock or stub it easily. */
@Service
public class DepartmentClient {

    private final RestClient restClient;

    public DepartmentClient(RestClient.Builder builder,
                            @Value("${app.department-service.url}") String departmentServiceUrl) {
        this.restClient = builder.baseUrl(departmentServiceUrl).build();
    }

    public boolean departmentExists(Long departmentId) {
        try {
            restClient.get()
                    .uri("/api/departments/{id}", departmentId)
                    .retrieve()
                    .toBodilessEntity();
            return true;
        } catch (HttpClientErrorException.NotFound e) {
            return false;
        } catch (RestClientException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "department-service is not reachable");
        }
    }
}
