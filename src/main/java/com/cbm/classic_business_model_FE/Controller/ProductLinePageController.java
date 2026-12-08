package com.cbm.classic_business_model_FE.Controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.client.RestClient;

@Controller
public class ProductLinePageController {

    private final RestClient restClient;

    public ProductLinePageController(
            @Value("${backend.api.base-url}") String backendUrl) {

        this.restClient = RestClient.builder()
                .baseUrl(backendUrl)
                .build();
    }

    @GetMapping("/product-lines")
    public String productLinePage() {
        return "product-lines/list";
    }

    @GetMapping("/product-lines/api")
    @ResponseBody
    public ResponseEntity<String> getProductLines() {

        return restClient.get()
                .uri("/api/product-lines")
                .retrieve()
                .toEntity(String.class);
    }
}