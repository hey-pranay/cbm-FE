package com.cbm.classic_business_model_FE.orders.dto;

import java.time.LocalDate;

public record OrdersDto(
        int orderNumber,
        LocalDate orderDate,
        LocalDate requiredDate,
        LocalDate shippedDate,
        String status,
        String comments,
        int customerNumber,
        String customerName
) {
}