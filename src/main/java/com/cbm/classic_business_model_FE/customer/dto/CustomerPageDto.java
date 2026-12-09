package com.cbm.classic_business_model_FE.customer.dto;

import java.util.List;

public record CustomerPageDto(
        List<CustomerDto> content,
        int number,
        int size,
        long totalElements,
        int totalPages,
        boolean first,
        boolean last,
        boolean empty
) {
}