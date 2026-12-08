package com.cbm.classic_business_model_FE.orders.dto;

import com.fasterxml.jackson.annotation.JsonAlias;

import java.util.List;

public record OrderMatrixPageDto(
        List<OrderMatrixRowDto> content,
        @JsonAlias("number") int currentPage,
        @JsonAlias("size") int pageSize,
        long totalElements,
        int totalPages,
        boolean first,
        boolean last
) {
}