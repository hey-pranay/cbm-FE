package com.cbm.classic_business_model_FE.employee.dto;

public record EmployeeDto(
        Integer employeeNumber,
        String fullName,
        String email,
        String jobTitle,
        String officeCity,
        String officeCountry,
        String managerName
) {
}