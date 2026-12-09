package com.cbm.classic_business_model_FE.Controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class WebController {

    @GetMapping("/")
    public String home() {
        return "home";
    }

    @GetMapping("/products/list")
    public String products() {
        return "products/list";
    }

//    @GetMapping("/employees/list")
//    public String employees() {
//        return "employees/list";
//    }

    @GetMapping("/product-lines/list")
    public String productLines() {
        return "product-lines/listings";
    }

    @GetMapping("/product-lines/add")
    public String addProductLine() {
        return "product-lines/add";
    }

    @GetMapping("/product-lines/update")
    public String updateProductLine() {
        return "product-lines/update";
    }

    @GetMapping("/product-lines/details")
    public String productLineDetails() {
        return "product-lines/details";
    }
}