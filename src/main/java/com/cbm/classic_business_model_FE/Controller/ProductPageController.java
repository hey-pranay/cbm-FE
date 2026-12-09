package com.cbm.classic_business_model_FE.Controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;
import org.springframework.http.ResponseEntity;
import org.springframework.http.MediaType;

@Controller
public class ProductPageController {

    private final RestClient restClient;

    public ProductPageController(
            @Value("${backend.api.base-url}") String backendUrl) {

        this.restClient = RestClient.builder()
                .baseUrl(backendUrl)
                .build();
    }

    @GetMapping("/products")
    public String productPage() {
        return "products/list";
    }

    @GetMapping("/products/api")
    @ResponseBody
    public ResponseEntity<String> getProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "") String search,
            @RequestParam(defaultValue = "") String category) {

        return restClient.get()
                .uri(builder -> builder
                        .path("/api/products")
                        .queryParam("page", page)
                        .queryParam("size", 10)
                        .queryParam("search", search)
                        .queryParam("category", category)
                        .build())
                .retrieve()
                .toEntity(String.class);
    }

    @GetMapping("/products/api/{code}")
    @ResponseBody
    public ResponseEntity<String> getProduct(
            @PathVariable String code) {

        return restClient.get()
                .uri("/api/products/{code}", code)
                .retrieve()
                .toEntity(String.class);
    }

    @PostMapping("/products/api")
    @ResponseBody
    public ResponseEntity<String> addProduct(
            @RequestBody String product) {

        return restClient.post()
                .uri("/api/products")
                .contentType(MediaType.APPLICATION_JSON)
                .body(product)
                .retrieve()
                .toEntity(String.class);
    }

    @PutMapping("/products/api/{code}")
    @ResponseBody
    public ResponseEntity<String> updateProduct(
            @PathVariable String code,
            @RequestBody String product) {

        return restClient.put()
                .uri("/api/products/{code}", code)
                .contentType(MediaType.APPLICATION_JSON)
                .body(product)
                .retrieve()
                .toEntity(String.class);
    }
}