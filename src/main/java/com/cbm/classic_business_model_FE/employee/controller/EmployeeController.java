package com.cbm.classic_business_model_FE.employee.controller;

import com.cbm.classic_business_model_FE.employee.client.EmployeeApiClient;
import com.cbm.classic_business_model_FE.employee.dto.*;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.server.ResponseStatusException;

@Controller
@RequestMapping("/employees")
public class EmployeeController {

    private final EmployeeApiClient employeeApiClient;

    public EmployeeController(
            EmployeeApiClient employeeApiClient
    ) {
        this.employeeApiClient = employeeApiClient;
    }

    // Screen 1: Employee dashboard
    @GetMapping({"", "/list"})
    public String listEmployees(

            @RequestParam(defaultValue = "0") int page,

            @RequestParam(defaultValue = "")
            String keyword,

            Model model
    ) {
        EmployeePageDto employeePage =
                employeeApiClient.getEmployees(
                        page, 10, keyword
                );

        model.addAttribute(
                "employees", employeePage.content());

        model.addAttribute(
                "totalEmployees",
                employeePage.totalElements());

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

    // Screen 2: Open Add Employee form
    @GetMapping("/add")
    public String showAddForm(Model model) {

        model.addAttribute(
                "employee", new EmployeeRequestDto());

        loadDropdowns(model, null);

        return "employees/add";
    }

    // Submit Add Employee form
    @PostMapping("/add")
    public String addEmployee(

            @ModelAttribute("employee")
            EmployeeRequestDto employee,

            BindingResult bindingResult,

            Model model,

            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            loadDropdowns(model, null);
            return "employees/add";
        }

        try {

            employeeApiClient.addEmployee(employee);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Employee added successfully!"
            );

            return "redirect:/employees/list";

        } catch (RestClientException ex) {

            model.addAttribute(
                    "errorMessage", getErrorMessage(ex));

            loadDropdowns(model, null);

            return "employees/add";
        }
    }

    // Screen 3: View Employee details
    @GetMapping("/{id}")
    public String viewEmployee(
            @PathVariable Integer id,
            Model model
    ) {
        EmployeeDetailsDto employee =
                fetchEmployee(id);

        model.addAttribute("employee", employee);

        return "employees/view";
    }

    // Screen 4: Open Edit Employee form
    @GetMapping("/{id}/edit")
    public String showEditForm(
            @PathVariable Integer id,
            Model model
    ) {
        EmployeeDetailsDto details =
                fetchEmployee(id);

        EmployeeRequestDto employee =
                convertToRequest(details);

        model.addAttribute("employee", employee);
        model.addAttribute("employeeId", id);

        loadDropdowns(model, id);

        return "employees/edit";
    }

    // Submit Edit Employee form
    @PostMapping("/{id}/edit")
    public String updateEmployee(

            @PathVariable Integer id,

            @ModelAttribute("employee")
            EmployeeRequestDto employee,

            BindingResult bindingResult,

            Model model,

            RedirectAttributes redirectAttributes
    ) {
        employee.setEmployeeNumber(id);
        model.addAttribute("employeeId", id);

        if (bindingResult.hasErrors()) {
            loadDropdowns(model, id);
            return "employees/edit";
        }

        try {

            employeeApiClient.updateEmployee(id, employee);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Employee updated successfully!"
            );

            return "redirect:/employees/list";

        } catch (RestClientException ex) {

            model.addAttribute(
                    "errorMessage", getErrorMessage(ex));

            loadDropdowns(model, id);

            return "employees/edit";
        }
    }

    // Retrieve dropdown values from backend
    private void loadDropdowns(
            Model model,
            Integer employeeId
    ) {
        model.addAttribute(
                "offices",
                employeeApiClient.getOffices()
        );

        model.addAttribute(
                "managers",
                employeeApiClient.getManagers()
                        .stream()
                        .filter(manager ->
                                !manager.employeeNumber()
                                        .equals(employeeId))
                        .toList()
        );
    }

    // Convert existing details to editable form
    private EmployeeRequestDto convertToRequest(
            EmployeeDetailsDto details
    ) {
        EmployeeRequestDto employee =
                new EmployeeRequestDto();

        employee.setEmployeeNumber(
                details.employeeNumber());

        employee.setFirstName(details.firstName());
        employee.setLastName(details.lastName());
        employee.setEmail(details.email());
        employee.setExtension(details.extension());
        employee.setJobTitle(details.jobTitle());
        employee.setOfficeCode(details.officeCode());
        employee.setReportsTo(details.reportsTo());

        return employee;
    }

    // Preserve backend HTTP status for details requests
    private EmployeeDetailsDto fetchEmployee(Integer id) {

        try {
            return employeeApiClient.getEmployeeById(id);

        } catch (RestClientResponseException ex) {

            throw new ResponseStatusException(
                    ex.getStatusCode(),
                    getErrorMessage(ex)
            );
        }
    }

    // Display understandable form errors
    private String getErrorMessage(RestClientException ex) {

        if (ex instanceof RestClientResponseException response) {

            int status = response.getStatusCode().value();

            if (status == 400) {
                return "Invalid employee information. "
                        + "Please check all fields.";
            }

            if (status == 404) {
                return "Employee not found.";
            }

            if (status == 409) {
                return "Employee number or email already exists.";
            }
        }

        return "Unable to complete the request. "
                + "Please check the backend connection "
                + "and try again.";
    }
}