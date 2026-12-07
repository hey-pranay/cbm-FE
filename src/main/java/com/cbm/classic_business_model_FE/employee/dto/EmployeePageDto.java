package com.cbm.classic_business_model_FE.employee.dto;

import java.util.List;

public record EmployeePageDto(
        List<EmployeeDto> content,
        int currentPage,
        int pageSize,
        long totalElements,
        int totalPages,
        boolean first,
        boolean last
) {
}