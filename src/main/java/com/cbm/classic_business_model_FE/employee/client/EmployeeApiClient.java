package com.cbm.classic_business_model_FE.employee.client;

import com.cbm.classic_business_model_FE.employee.dto.EmployeePageDto;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class EmployeeApiClient {

    private final RestClient restClient;

    public EmployeeApiClient(
            @Value("${backend.api.base-url}")
            String backendUrl) {

        this.restClient = RestClient.builder()
                .baseUrl(backendUrl)
                .build();
    }

    public EmployeePageDto getEmployees(
            int page,
            int size,
            String keyword) {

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
}