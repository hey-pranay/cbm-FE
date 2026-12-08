package com.cbm.classic_business_model_FE.orders.controller;

import com.cbm.classic_business_model_FE.orders.client.OrdersApiClient;
import com.cbm.classic_business_model_FE.orders.dto.OrderDetailsDto;
import com.cbm.classic_business_model_FE.orders.dto.OrderDetailsIdDto;
import com.cbm.classic_business_model_FE.orders.dto.OrderDetailsPageDto;
import com.cbm.classic_business_model_FE.orders.dto.OrderMatrixPageDto;
import com.cbm.classic_business_model_FE.orders.dto.OrdersDto;
import com.cbm.classic_business_model_FE.orders.dto.OrdersPageDto;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/orders")
public class OrdersController {

    private final OrdersApiClient ordersApiClient;

    public OrdersController(OrdersApiClient ordersApiClient) {
        this.ordersApiClient = ordersApiClient;
    }

    @GetMapping({"", "/list"})
    public String listOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(name = "q", required = false, defaultValue = "") String query,
            @RequestParam(name = "orderNumber", required = false) Integer orderNumber,
            @RequestParam(name = "customerNumber", required = false) Integer customerNumber,
            @RequestParam(name = "status", required = false, defaultValue = "") String status,
            Model model
    ) {
        OrdersPageDto ordersPage = ordersApiClient.getOrders(
                page, size, query, orderNumber, customerNumber, status
        );

        Set<Integer> customerIds = ordersPage.content().stream()
                .map(OrdersDto::customerNumber)
                .collect(Collectors.toSet());
        Map<Integer, String> customerNames = ordersApiClient.getCustomerNames(customerIds);

        model.addAttribute("orders", ordersPage.content());
        model.addAttribute("customerNames", customerNames);
        model.addAttribute("totalOrders", ordersPage.totalElements());
        model.addAttribute("currentPage", ordersPage.currentPage());
        model.addAttribute("totalPages", ordersPage.totalPages());
        model.addAttribute("pageSize", ordersPage.pageSize());
        model.addAttribute("first", ordersPage.first());
        model.addAttribute("last", ordersPage.last());

        model.addAttribute("q", query);
        model.addAttribute("orderNumber", orderNumber);
        model.addAttribute("customerNumber", customerNumber);
        model.addAttribute("status", status);

        return "orders/list";
    }

    @GetMapping("/{orderNumber}")
    public String viewOrder(@PathVariable int orderNumber, Model model, RedirectAttributes redirectAttributes) {
        return ordersApiClient.getOrderById(orderNumber)
                .map(order -> {
                    Map<Integer, String> names = ordersApiClient.getCustomerNames(Set.of(order.customerNumber()));
                    String resolvedName = (order.customerName() != null && !order.customerName().isBlank())
                            ? order.customerName()
                            : names.getOrDefault(order.customerNumber(), "—");
                    model.addAttribute("order", order);
                    model.addAttribute("customerName", resolvedName);
                    return "orders/detail";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("errorMessage", "Order Number " + orderNumber + " not found.");
                    return "redirect:/orders/list";
                });
    }

    @GetMapping("/new")
    public String newOrderForm(Model model) {
        model.addAttribute("isEdit", false);
        model.addAttribute("orderForm", new OrdersDto(
                0, LocalDate.now(), LocalDate.now().plusDays(7), null, "In Process", "", 0, null
        ));
        return "orders/form";
    }

    @GetMapping("/{orderNumber}/edit")
    public String editOrderForm(@PathVariable int orderNumber, Model model, RedirectAttributes redirectAttributes) {
        return ordersApiClient.getOrderById(orderNumber)
                .map(order -> {
                    model.addAttribute("isEdit", true);
                    model.addAttribute("orderForm", order);
                    return "orders/form";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("errorMessage", "Order Number " + orderNumber + " not found.");
                    return "redirect:/orders/list";
                });
    }

    @PostMapping("/save")
    public String saveOrder(
            @RequestParam(defaultValue = "false") boolean isEdit,
            @ModelAttribute("orderForm") OrdersDto form,
            RedirectAttributes redirectAttributes
    ) {
        String normalizedComments = (form.comments() != null && form.comments().isBlank()) ? null : form.comments();
        OrdersDto payload = new OrdersDto(
                form.orderNumber(),
                form.orderDate(),
                form.requiredDate(),
                form.shippedDate(),
                form.status(),
                normalizedComments,
                form.customerNumber(),
                form.customerName()
        );

        if (isEdit) {
            ordersApiClient.updateOrder(payload.orderNumber(), payload);
            redirectAttributes.addFlashAttribute("successMessage", "Order Number " + payload.orderNumber() + " updated.");
        } else {
            OrdersDto created = ordersApiClient.createOrder(payload);
            redirectAttributes.addFlashAttribute("successMessage", "Order Number " + created.orderNumber() + " created.");
        }

        return "redirect:/orders/list";
    }

    @GetMapping("/details/list")
    public String listOrderDetails(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(name = "q", required = false, defaultValue = "") String query,
            @RequestParam(name = "orderNumber", required = false) Integer orderNumber,
            @RequestParam(name = "productCode", required = false, defaultValue = "") String productCode,
            Model model
    ) {
        OrderDetailsPageDto detailsPage = ordersApiClient.getOrderDetails(
                page, size, query, orderNumber, productCode
        );

        model.addAttribute("details", detailsPage.content());
        model.addAttribute("totalDetails", detailsPage.totalElements());
        model.addAttribute("currentPage", detailsPage.currentPage());
        model.addAttribute("totalPages", detailsPage.totalPages());
        model.addAttribute("pageSize", detailsPage.pageSize());
        model.addAttribute("first", detailsPage.first());
        model.addAttribute("last", detailsPage.last());

        model.addAttribute("q", query);
        model.addAttribute("orderNumber", orderNumber);
        model.addAttribute("productCode", productCode);

        return "orders/details-list";
    }

    @GetMapping("/details/new")
    public String newDetailForm(Model model) {
        model.addAttribute("isEdit", false);
        model.addAttribute("orderNumber", 0);
        model.addAttribute("productCode", "");
        model.addAttribute("quantityOrdered", 1);
        model.addAttribute("priceEach", BigDecimal.ZERO);
        model.addAttribute("orderLineNumber", (short) 1);
        return "orders/details-form";
    }

    @GetMapping("/details/{orderNumber}/{productCode}/edit")
    public String editDetailForm(
            @PathVariable int orderNumber,
            @PathVariable String productCode,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        return ordersApiClient.getOrderDetailById(orderNumber, productCode)
                .map(detail -> {
                    model.addAttribute("isEdit", true);
                    model.addAttribute("orderNumber", detail.id().orderNumber());
                    model.addAttribute("productCode", detail.id().productCode());
                    model.addAttribute("quantityOrdered", detail.quantityOrdered());
                    model.addAttribute("priceEach", detail.priceEach());
                    model.addAttribute("orderLineNumber", detail.orderLineNumber());
                    return "orders/details-form";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("errorMessage",
                            "Order detail not found for Order Number " + orderNumber + " and Product " + productCode);
                    return "redirect:/orders/details/list";
                });
    }

    @PostMapping("/details/save")
    public String saveDetail(
            @RequestParam(defaultValue = "false") boolean isEdit,
            @RequestParam int orderNumber,
            @RequestParam String productCode,
            @RequestParam int quantityOrdered,
            @RequestParam BigDecimal priceEach,
            @RequestParam short orderLineNumber,
            RedirectAttributes redirectAttributes
    ) {
        String trimmedCode = productCode.trim();
        OrderDetailsDto payload = new OrderDetailsDto(
                new OrderDetailsIdDto(orderNumber, trimmedCode),
                quantityOrdered,
                priceEach,
                orderLineNumber
        );

        if (isEdit) {
            ordersApiClient.updateOrderDetail(orderNumber, trimmedCode, payload);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Updated line item for Order Number " + orderNumber + " / " + trimmedCode);
        } else {
            ordersApiClient.createOrderDetail(payload);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Created line item for Order Number " + orderNumber + " / " + trimmedCode);
        }

        return "redirect:/orders/details/list";
    }

    @GetMapping("/matrix/list")
    public String matrixView(
            @RequestParam(name = "mode", required = false, defaultValue = "order") String mode,
            @RequestParam(name = "orderNumber", required = false) Integer orderNumber,
            @RequestParam(name = "productCode", required = false, defaultValue = "") String productCode,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model
    ) {
        String activeMode = ("product".equalsIgnoreCase(mode) || (orderNumber == null && productCode != null && !productCode.isBlank()))
                ? "product"
                : "order";

        OrderMatrixPageDto matrixPage;
        if ("product".equals(activeMode)) {
            matrixPage = (productCode != null && !productCode.isBlank())
                    ? ordersApiClient.getMatrixByProductCode(productCode, page, size)
                    : new OrderMatrixPageDto(Collections.emptyList(), 0, size, 0, 0, true, true);
        } else {
            matrixPage = (orderNumber != null && orderNumber > 0)
                    ? ordersApiClient.getMatrixByOrderNumber(orderNumber, page, size)
                    : new OrderMatrixPageDto(Collections.emptyList(), 0, size, 0, 0, true, true);
        }

        model.addAttribute("mode", activeMode);
        model.addAttribute("orderNumber", orderNumber);
        model.addAttribute("productCode", productCode);

        model.addAttribute("rows", matrixPage.content());
        model.addAttribute("totalRows", matrixPage.totalElements());
        model.addAttribute("currentPage", matrixPage.currentPage());
        model.addAttribute("totalPages", matrixPage.totalPages());
        model.addAttribute("pageSize", matrixPage.pageSize());
        model.addAttribute("first", matrixPage.first());
        model.addAttribute("last", matrixPage.last());

        return "orders/matrix-list";
    }
}