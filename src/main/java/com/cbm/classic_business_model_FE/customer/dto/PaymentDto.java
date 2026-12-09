package com.cbm.classic_business_model_FE.customer.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PaymentDto(
        Integer customerNumber,
        String checkNumber,
        LocalDate paymentDate,
        BigDecimal amount
) {
}