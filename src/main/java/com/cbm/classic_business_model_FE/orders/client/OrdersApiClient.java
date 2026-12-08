package com.cbm.classic_business_model_FE.orders.client;

import com.cbm.classic_business_model_FE.orders.dto.OrderDetailsDto;
import com.cbm.classic_business_model_FE.orders.dto.OrderDetailsPageDto;
import com.cbm.classic_business_model_FE.orders.dto.OrderMatrixPageDto;
import com.cbm.classic_business_model_FE.orders.dto.OrdersDto;
import com.cbm.classic_business_model_FE.orders.dto.OrdersPageDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class OrdersApiClient {

    private final RestClient restClient;

    public OrdersApiClient(@Value("${backend.api.base-url}") String backendUrl) {
        this.restClient = RestClient.builder()
                .baseUrl(backendUrl)
                .build();
    }

    public record CustomerInfo(int customerNumber, String customerName) {
    }

    public Map<Integer, String> getCustomerNames(Set<Integer> customerNumbers) {
        if (customerNumbers == null || customerNumbers.isEmpty()) {
            return Collections.emptyMap();
        }
        try {
            List<CustomerInfo> customers = restClient.get()
                    .uri("/api/customers")
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<CustomerInfo>>() {});
            if (customers == null || customers.isEmpty()) {
                return Collections.emptyMap();
            }
            return customers.stream()
                    .filter(c -> customerNumbers.contains(c.customerNumber()))
                    .collect(Collectors.toMap(
                            CustomerInfo::customerNumber,
                            c -> (c.customerName() != null && !c.customerName().isBlank()) ? c.customerName() : "—",
                            (a, b) -> a
                    ));
        } catch (Exception ex) {
            return Collections.emptyMap();
        }
    }

    public OrdersPageDto getOrders(
            int page,
            int size,
            String query,
            Integer orderNumber,
            Integer customerNumber,
            String status
    ) {
        int safeInputPage = Math.max(0, page);
        int effectiveSize = (size <= 0) ? 10 : Math.min(size, 200);

        boolean hasFilter = (query != null && !query.isBlank())
                || orderNumber != null
                || customerNumber != null
                || (status != null && !status.isBlank());

        if (!hasFilter) {
            OrdersPageDto response = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/orders")
                            .queryParam("page", safeInputPage)
                            .queryParam("size", effectiveSize)
                            .build())
                    .retrieve()
                    .body(OrdersPageDto.class);

            if (response != null && response.content() != null) {
                return response;
            }
            return new OrdersPageDto(Collections.emptyList(), safeInputPage, effectiveSize, 0, 0, true, true);
        }

        List<OrdersDto> matches = restClient.get()
                .uri(uriBuilder -> {
                    var builder = uriBuilder.path("/api/orders/search");
                    if (query != null && !query.isBlank()) {
                        builder.queryParam("q", query.trim());
                    }
                    if (orderNumber != null) {
                        builder.queryParam("orderNumber", orderNumber);
                    }
                    if (customerNumber != null) {
                        builder.queryParam("customerNumber", customerNumber);
                    }
                    if (status != null && !status.isBlank()) {
                        builder.queryParam("status", status.trim());
                    }
                    return builder.build();
                })
                .retrieve()
                .body(new ParameterizedTypeReference<List<OrdersDto>>() {});

        return paginateList(matches, safeInputPage, effectiveSize, OrdersPageDto::new);
    }

    public Optional<OrdersDto> getOrderById(int orderNumber) {
        try {
            OrdersDto order = restClient.get()
                    .uri("/api/orders/{orderNumber}", orderNumber)
                    .retrieve()
                    .body(OrdersDto.class);
            return Optional.ofNullable(order);
        } catch (HttpClientErrorException.NotFound ex) {
            return Optional.empty();
        }
    }

    public OrdersDto createOrder(OrdersDto order) {
        return restClient.post()
                .uri("/api/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .body(order)
                .retrieve()
                .body(OrdersDto.class);
    }

    public Optional<OrdersDto> updateOrder(int orderNumber, OrdersDto updatedOrder) {
        try {
            OrdersDto saved = restClient.put()
                    .uri("/api/orders/{orderNumber}", orderNumber)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(updatedOrder)
                    .retrieve()
                    .body(OrdersDto.class);
            return Optional.ofNullable(saved);
        } catch (HttpClientErrorException.NotFound ex) {
            return Optional.empty();
        }
    }

    public OrderDetailsPageDto getOrderDetails(
            int page,
            int size,
            String query,
            Integer orderNumber,
            String productCode
    ) {
        int safeInputPage = Math.max(0, page);
        int effectiveSize = (size <= 0) ? 10 : Math.min(size, 200);

        boolean hasFilter = (query != null && !query.isBlank())
                || orderNumber != null
                || (productCode != null && !productCode.isBlank());

        if (!hasFilter) {
            OrderDetailsPageDto response = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/order-details")
                            .queryParam("page", safeInputPage)
                            .queryParam("size", effectiveSize)
                            .build())
                    .retrieve()
                    .body(OrderDetailsPageDto.class);

            if (response != null && response.content() != null) {
                return response;
            }
            return new OrderDetailsPageDto(Collections.emptyList(), safeInputPage, effectiveSize, 0, 0, true, true);
        }

        List<OrderDetailsDto> matches = restClient.get()
                .uri(uriBuilder -> {
                    var builder = uriBuilder.path("/api/order-details/search");
                    if (query != null && !query.isBlank()) {
                        builder.queryParam("q", query.trim());
                    }
                    if (orderNumber != null) {
                        builder.queryParam("orderNumber", orderNumber);
                    }
                    if (productCode != null && !productCode.isBlank()) {
                        builder.queryParam("productCode", productCode.trim());
                    }
                    return builder.build();
                })
                .retrieve()
                .body(new ParameterizedTypeReference<List<OrderDetailsDto>>() {});

        return paginateList(matches, safeInputPage, effectiveSize, OrderDetailsPageDto::new);
    }

    public Optional<OrderDetailsDto> getOrderDetailById(int orderNumber, String productCode) {
        try {
            OrderDetailsDto detail = restClient.get()
                    .uri("/api/order-details/{orderNumber}/{productCode}", orderNumber, productCode)
                    .retrieve()
                    .body(OrderDetailsDto.class);
            return Optional.ofNullable(detail);
        } catch (HttpClientErrorException.NotFound ex) {
            return Optional.empty();
        }
    }

    public OrderDetailsDto createOrderDetail(OrderDetailsDto detail) {
        return restClient.post()
                .uri("/api/order-details")
                .contentType(MediaType.APPLICATION_JSON)
                .body(detail)
                .retrieve()
                .body(OrderDetailsDto.class);
    }

    public Optional<OrderDetailsDto> updateOrderDetail(int orderNumber, String productCode, OrderDetailsDto updated) {
        try {
            OrderDetailsDto saved = restClient.put()
                    .uri("/api/order-details/{orderNumber}/{productCode}", orderNumber, productCode)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(updated)
                    .retrieve()
                    .body(OrderDetailsDto.class);
            return Optional.ofNullable(saved);
        } catch (HttpClientErrorException.NotFound ex) {
            return Optional.empty();
        }
    }

    public OrderMatrixPageDto getMatrixByOrderNumber(int orderNumber, int page, int size) {
        int safePage = Math.max(0, page);
        int effectiveSize = (size <= 0) ? 10 : Math.min(size, 200);
        try {
            OrderMatrixPageDto response = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/orders-matrix/by-order/{orderNumber}")
                            .queryParam("page", safePage)
                            .queryParam("size", effectiveSize)
                            .build(orderNumber))
                    .retrieve()
                    .body(OrderMatrixPageDto.class);

            return (response != null && response.content() != null)
                    ? response
                    : new OrderMatrixPageDto(Collections.emptyList(), safePage, effectiveSize, 0, 0, true, true);
        } catch (HttpClientErrorException.BadRequest | HttpClientErrorException.NotFound ex) {
            return new OrderMatrixPageDto(Collections.emptyList(), safePage, effectiveSize, 0, 0, true, true);
        }
    }

    public OrderMatrixPageDto getMatrixByProductCode(String productCode, int page, int size) {
        int safePage = Math.max(0, page);
        int effectiveSize = (size <= 0) ? 10 : Math.min(size, 200);
        String trimmed = productCode.trim();
        try {
            OrderMatrixPageDto response = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/orders-matrix/by-product/{productCode}")
                            .queryParam("page", safePage)
                            .queryParam("size", effectiveSize)
                            .build(trimmed))
                    .retrieve()
                    .body(OrderMatrixPageDto.class);

            return (response != null && response.content() != null)
                    ? response
                    : new OrderMatrixPageDto(Collections.emptyList(), safePage, effectiveSize, 0, 0, true, true);
        } catch (HttpClientErrorException.BadRequest | HttpClientErrorException.NotFound ex) {
            return new OrderMatrixPageDto(Collections.emptyList(), safePage, effectiveSize, 0, 0, true, true);
        }
    }

    @FunctionalInterface
    private interface PageFactory<T, P> {
        P create(List<T> content, int currentPage, int pageSize, long totalElements, int totalPages, boolean first, boolean last);
    }

    private <T, P> P paginateList(List<T> matches, int safeInputPage, int effectiveSize, PageFactory<T, P> factory) {
        List<T> list = (matches != null) ? matches : Collections.emptyList();
        int total = list.size();
        int totalPages = (total == 0) ? 0 : (int) Math.ceil((double) total / effectiveSize);
        int safePage = (totalPages == 0) ? 0 : Math.min(safeInputPage, totalPages - 1);
        int fromIndex = Math.min(safePage * effectiveSize, total);
        int toIndex = Math.min(fromIndex + effectiveSize, total);

        List<T> pageContent = list.subList(fromIndex, toIndex);
        boolean isFirst = safePage == 0;
        boolean isLast = totalPages == 0 || safePage >= totalPages - 1;

        return factory.create(pageContent, safePage, effectiveSize, total, totalPages, isFirst, isLast);
    }
}