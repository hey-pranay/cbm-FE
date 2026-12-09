package com.cbm.classic_business_model_FE.orders.dto;

import java.math.BigDecimal;

public record OrderDetailsDto(
        OrderDetailsIdDto id,
        int quantityOrdered,
        BigDecimal priceEach,
        short orderLineNumber
) {
}