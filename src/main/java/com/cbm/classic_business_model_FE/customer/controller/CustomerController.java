package com.cbm.classic_business_model_FE.customer.controller;

import com.cbm.classic_business_model_FE.customer.client.CustomerApiClient;
import com.cbm.classic_business_model_FE.customer.dto.CustomerDto;
import com.cbm.classic_business_model_FE.customer.dto.CustomerPageDto;
import com.cbm.classic_business_model_FE.customer.dto.PaymentDto;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

@Controller
@RequestMapping("/customers")
public class CustomerController {

    private final CustomerApiClient customerApiClient;

    private static final int PAGE_SIZE = 10;

    public CustomerController(CustomerApiClient customerApiClient) {
        this.customerApiClient = customerApiClient;
    }

    @GetMapping("/list")
    public String listCustomers(
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "keyword", defaultValue = "") String keyword,
            @RequestParam(name = "country", defaultValue = "") String country,
            @RequestParam(name = "city", defaultValue = "") String city,
            Model model) {

        page = Math.max(page, 0);

        keyword = keyword.trim();
        country = country.trim();
        city = city.trim();

        model.addAttribute("keyword", keyword);
        model.addAttribute("country", country);
        model.addAttribute("city", city);

        try {

            if (keyword.isBlank()
                    && country.isBlank()
                    && city.isBlank()) {

                CustomerPageDto customerPage =
                        customerApiClient.getCustomers(page);

                if (customerPage.totalPages() > 0
                        && page >= customerPage.totalPages()) {

                    page = customerPage.totalPages() - 1;

                    customerPage =
                            customerApiClient.getCustomers(page);
                }

                model.addAttribute(
                        "customers", customerPage.content());

                model.addAttribute(
                        "currentPage", customerPage.number());

                model.addAttribute(
                        "pageSize", customerPage.size());

                model.addAttribute(
                        "totalCustomers", customerPage.totalElements());

                model.addAttribute(
                        "totalPages", customerPage.totalPages());

                model.addAttribute("first", customerPage.first());

                model.addAttribute("last", customerPage.last());

                return "customers/list";
            }

            List<CustomerDto> customers;

            if (!keyword.isBlank()) {

                customers =
                        customerApiClient.searchCustomers(keyword);

            } else if (!country.isBlank()) {

                customers =
                        customerApiClient.getCustomersByCountry(country);

            } else {

                customers =
                        customerApiClient.getCustomersByCity(city);
            }

            String selectedCountry = country;
            String selectedCity = city;

            customers = customers.stream()

                    .filter(customer ->
                            selectedCountry.isBlank()
                                    || containsIgnoreCase(customer.country(), selectedCountry))

                    .filter(customer ->
                            selectedCity.isBlank()
                                    || containsIgnoreCase(customer.city(), selectedCity))

                    .sorted(Comparator.comparing(
                            CustomerDto::customerNumber))

                    .toList();

            int totalCustomers = customers.size();

            int totalPages = (int) Math.ceil(
                    (double) totalCustomers / PAGE_SIZE);

            if (totalPages > 0 && page >= totalPages) {
                page = totalPages - 1;
            }

            if (totalPages == 0) {
                page = 0;
            }

            int start = Math.min(
                    page * PAGE_SIZE, totalCustomers);

            int end = Math.min(
                    start + PAGE_SIZE, totalCustomers);

            List<CustomerDto> paginatedCustomers =
                    customers.subList(start, end);

            model.addAttribute(
                    "customers", paginatedCustomers);

            model.addAttribute("currentPage", page);

            model.addAttribute("pageSize", PAGE_SIZE);

            model.addAttribute(
                    "totalCustomers", totalCustomers);

            model.addAttribute("totalPages", totalPages);

            model.addAttribute("first", page == 0);

            model.addAttribute(
                    "last", totalPages == 0 || page >= totalPages - 1);

        } catch (RestClientException e) {

            model.addAttribute(
                    "error",
                    "Unable to retrieve customers from the backend.");

            model.addAttribute("customers", List.of());
            model.addAttribute("currentPage", 0);
            model.addAttribute("pageSize", PAGE_SIZE);
            model.addAttribute("totalCustomers", 0);
            model.addAttribute("totalPages", 0);
            model.addAttribute("first", true);
            model.addAttribute("last", true);
        }

        return "customers/list";
    }

    @GetMapping("/{id}/view")
    public String viewCustomer(
            @PathVariable("id") Integer id,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {

            CustomerDto customer =
                    customerApiClient.getCustomerById(id);

            model.addAttribute("customer", customer);

            return "customers/view";

        } catch (RestClientException e) {

            redirectAttributes.addFlashAttribute(
                    "error", getErrorMessage(e));

            return "redirect:/customers/list";
        }
    }

    @GetMapping("/add")
    public String addCustomerForm(Model model) {

        model.addAttribute("customer",
                new CustomerDto(
                        null,
                        "",
                        "",
                        "",
                        "",
                        "",
                        "",
                        "",
                        "",
                        "",
                        "",
                        null,
                        null
                ));

        loadRepresentatives(model);
        return "customers/add";
    }

    @PostMapping("/add")
    public String createCustomer(
            @ModelAttribute("customer") CustomerDto customer,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("error", "Invalid customer details. Please check your input.");
            loadRepresentatives(model);
            return "customers/add";
        }

        try {

            customerApiClient.createCustomer(customer);

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Customer added successfully.");

            return "redirect:/customers/list";

        } catch (RestClientException e) {

            model.addAttribute("customer", customer);

            model.addAttribute("error", getErrorMessage(e));

            loadRepresentatives(model);
            return "customers/add";
        }
    }

    @GetMapping("/{id}/edit")
    public String editCustomerForm(
            @PathVariable("id") Integer id,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {

            CustomerDto customer =
                    customerApiClient.getCustomerById(id);

            model.addAttribute("customer", customer);

            loadRepresentatives(model);
            return "customers/edit";

        } catch (RestClientException e) {

            redirectAttributes.addFlashAttribute(
                    "error", getErrorMessage(e));

            return "redirect:/customers/list";
        }
    }

    @PostMapping("/{id}/edit")
    public String updateCustomer(
            @PathVariable("id") Integer id,
            @ModelAttribute("customer") CustomerDto customer,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("error", "Invalid customer details. Please check your input.");
            loadRepresentatives(model);
            return "customers/edit";
        }

        try {

            customerApiClient.updateCustomer(id, customer);

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Customer updated successfully.");

            return "redirect:/customers/" + id + "/view";

        } catch (RestClientException e) {

            model.addAttribute("customer", customer);

            model.addAttribute("error", getErrorMessage(e));

            loadRepresentatives(model);
            return "customers/edit";
        }
    }

    @GetMapping("/{id}/payments")
    public String viewPayments(
            @PathVariable("id") Integer id,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {

            CustomerDto customer =
                    customerApiClient.getCustomerById(id);

            List<PaymentDto> payments =
                    customerApiClient.getCustomerPayments(id);

            BigDecimal totalAmount = payments.stream()
                    .map(PaymentDto::amount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            model.addAttribute("customer", customer);

            model.addAttribute("payments", payments);

            model.addAttribute("totalPayments", payments.size());

            model.addAttribute("totalAmount", totalAmount);

            return "customers/payments";

        } catch (RestClientException e) {

            redirectAttributes.addFlashAttribute(
                    "error", getErrorMessage(e));

            return "redirect:/customers/list";
        }
    }

    private void loadRepresentatives(Model model) {
        try {
            model.addAttribute("representatives",
                    customerApiClient.getSalesRepresentatives());
            model.addAttribute("representativesUnavailable", false);
        } catch (RestClientException e) {
            model.addAttribute("representatives", List.of());
            model.addAttribute("representativesUnavailable", true);
            model.addAttribute("representativeError",
                    "Unable to load employees. Please reload the form before submitting.");
        }
    }

    private boolean containsIgnoreCase(String value, String search) {
        return value != null && value.toLowerCase(Locale.ROOT)
                .contains(search.toLowerCase(Locale.ROOT));
    }

    private String getErrorMessage(RestClientException exception) {

        if (exception instanceof RestClientResponseException response) {

            int status = response.getStatusCode().value();

            return switch (status) {

                case 400 -> "Invalid customer details. Please check your input.";

                case 404 -> "Customer not found.";

                case 409 -> "Customer number already exists.";

                default -> "Unable to complete the request. Please try again.";
            };
        }

        return "Unable to connect to the backend server.";
    }
}
