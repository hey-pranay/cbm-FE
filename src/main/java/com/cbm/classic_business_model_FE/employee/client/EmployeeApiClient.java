package com.cbm.classic_business_model_FE.employee.client;
//communication layer between the frontend and backend
import com.cbm.classic_business_model_FE.employee.dto.*;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;

@Component
public class EmployeeApiClient {

    private final RestClient restClient;

    public EmployeeApiClient(
            @Value("${backend.api.base-url}")
            String backendUrl
    ) {
        this.restClient = RestClient.builder()
                .baseUrl(backendUrl)
                .build();
    }

    // List, search and pagination
    public EmployeePageDto getEmployees(
            int page,
            int size,
            String keyword
    ) {
        return restClient
                .get()
                .uri(uriBuilder -> uriBuilder
                        .path("/api/employees")
                        .queryParam("page", page)
                        .queryParam("size", size)
                        .queryParam("keyword", keyword)
                        .build())
                .retrieve()
                .body(EmployeePageDto.class);
    }

    // View employee
    public EmployeeDetailsDto getEmployeeById(
            Integer id
    ) {
        return restClient
                .get()
                .uri("/api/employees/{id}", id)
                .retrieve()
                .body(EmployeeDetailsDto.class);
    }

    // Add employee
    public EmployeeDetailsDto addEmployee(
            EmployeeRequestDto employee
    ) {
        return restClient
                .post()
                .uri("/api/employees")
                .contentType(MediaType.APPLICATION_JSON)
                .body(employee)
                .retrieve()
                .body(EmployeeDetailsDto.class);
    }

    // Update employee
    public EmployeeDetailsDto updateEmployee(
            Integer id,
            EmployeeRequestDto employee
    ) {
        return restClient
                .put()
                .uri("/api/employees/{id}", id)
                .contentType(MediaType.APPLICATION_JSON)
                .body(employee)
                .retrieve()
                .body(EmployeeDetailsDto.class);
    }

    // Office dropdown
    public List<OfficeOptionDto> getOffices() {

        return restClient
                .get()
                .uri("/api/employees/offices")
                .retrieve()
                .body(new ParameterizedTypeReference<
                        List<OfficeOptionDto>>() {});
    }

    // Reporting manager dropdown
    public List<ManagerOptionDto> getManagers() {

        return restClient
                .get()
                .uri("/api/employees/managers")
                .retrieve()
                .body(new ParameterizedTypeReference<
                        List<ManagerOptionDto>>() {});
    }
}