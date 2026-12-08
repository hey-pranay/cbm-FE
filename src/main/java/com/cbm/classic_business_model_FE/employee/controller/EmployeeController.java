package com.cbm.classic_business_model_FE.employee.controller;

import com.cbm.classic_business_model_FE.employee.client.EmployeeApiClient;
import com.cbm.classic_business_model_FE.employee.dto.EmployeePageDto;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/employees")
public class EmployeeController {

    private final EmployeeApiClient employeeApiClient;

    public EmployeeController(
            EmployeeApiClient employeeApiClient) {

        this.employeeApiClient = employeeApiClient;
    }

    @GetMapping({"", "/list"})
    public String listEmployees(

            @RequestParam(defaultValue = "0") int page,

            @RequestParam(defaultValue = "") String keyword,

            Model model
    ) {

        EmployeePageDto employeePage =
                employeeApiClient.getEmployees(
                        page, 10, keyword
                );

        model.addAttribute(
                "employees", employeePage.content());

        model.addAttribute(
                "totalEmployees", employeePage.totalElements());

        model.addAttribute(
                "currentPage", employeePage.currentPage());

        model.addAttribute(
                "totalPages", employeePage.totalPages());

        model.addAttribute(
                "pageSize", employeePage.pageSize());

        model.addAttribute(
                "first", employeePage.first());

        model.addAttribute(
                "last", employeePage.last());

        model.addAttribute("keyword", keyword);

        return "product-lines/listings";
    }
}