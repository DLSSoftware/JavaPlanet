package com.example.employeeservice.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

/** Tests the HTTP call to department-service with a fake server (no real department-service needed). */
class DepartmentClientTest {

    private MockRestServiceServer server;
    private DepartmentClient departmentClient;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder();
        server = MockRestServiceServer.bindTo(builder).build();
        departmentClient = new DepartmentClient(builder, "http://localhost:8081");
    }

    @Test
    void departmentExists_returnsTrueWhenServiceReturns200() {
        server.expect(requestTo("http://localhost:8081/api/departments/1"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("{\"id\":1,\"name\":\"Engineering\"}", MediaType.APPLICATION_JSON));

        assertTrue(departmentClient.departmentExists(1L));
        server.verify();
    }

    @Test
    void departmentExists_returnsFalseWhenServiceReturns404() {
        server.expect(requestTo("http://localhost:8081/api/departments/99"))
                .andRespond(withStatus(HttpStatus.NOT_FOUND));

        assertFalse(departmentClient.departmentExists(99L));
        server.verify();
    }

    @Test
    void departmentExists_throws503WhenServiceFails() {
        server.expect(requestTo("http://localhost:8081/api/departments/1"))
                .andRespond(withServerError());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> departmentClient.departmentExists(1L));

        assertEquals(503, ex.getStatusCode().value());
    }
}
