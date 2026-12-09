package com.cbm.classic_business_model_FE.customer.client;

import com.cbm.classic_business_model_FE.customer.dto.CustomerDto;
import com.cbm.classic_business_model_FE.customer.dto.CustomerPageDto;
import com.cbm.classic_business_model_FE.customer.dto.PaymentDto;
import com.cbm.classic_business_model_FE.customer.dto.SalesRepresentativeDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;

@Component
public class CustomerApiClient {

    private final RestClient restClient;

    public CustomerApiClient(
            @Value("${backend.api.base-url}") String backendUrl) {

        this.restClient = RestClient.builder()
                .baseUrl(backendUrl)
                .build();
    }

    public CustomerPageDto getCustomers(int page) {

        return restClient.get()
                .uri("/api/customers?page={page}", page)
                .retrieve()
                .body(CustomerPageDto.class);
    }

    public CustomerDto getCustomerById(Integer id) {

        return restClient.get()
                .uri("/api/customers/{id}", id)
                .retrieve()
                .body(CustomerDto.class);
    }

    public List<CustomerDto> searchCustomers(String name) {

        return restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/api/customers/search")
                        .queryParam("name", name)
                        .build())
                .retrieve()
                .body(new ParameterizedTypeReference<List<CustomerDto>>() {});
    }

    public List<CustomerDto> getCustomersByCountry(String country) {

        return restClient.get()
                .uri("/api/customers/country/{country}", country)
                .retrieve()
                .body(new ParameterizedTypeReference<List<CustomerDto>>() {});
    }

    public List<CustomerDto> getCustomersByCity(String city) {

        return restClient.get()
                .uri("/api/customers/city/{city}", city)
                .retrieve()
                .body(new ParameterizedTypeReference<List<CustomerDto>>() {});
    }

    public CustomerDto createCustomer(CustomerDto customer) {

        return restClient.post()
                .uri("/api/customers")
                .body(customer)
                .retrieve()
                .body(CustomerDto.class);
    }

    public CustomerDto updateCustomer(Integer id, CustomerDto customer) {

        return restClient.put()
                .uri("/api/customers/{id}", id)
                .body(customer)
                .retrieve()
                .body(CustomerDto.class);
    }

    public List<PaymentDto> getCustomerPayments(Integer id) {

        return restClient.get()
                .uri("/api/customers/{id}/payments", id)
                .retrieve()
                .body(new ParameterizedTypeReference<List<PaymentDto>>() {});
    }

    public List<SalesRepresentativeDto> getSalesRepresentatives() {

        return restClient.get()
                .uri("/api/customers/representatives")
                .retrieve()
                .body(new ParameterizedTypeReference<
                        List<SalesRepresentativeDto>>() {});
    }
}