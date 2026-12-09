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

    @GetMapping("/customers/list")
    public String customers() {
        return "customers/list";
    }

    @GetMapping("/product-lines/list")
    public String productLines() {
        return "product-lines/list";
    }

    // Handled by OrdersController (@RequestMapping("/orders") + @GetMapping({"", "/list"}))
    // @GetMapping("/orders/list")
    // public String orders() {
    //     return "orders/list";
    // }
}