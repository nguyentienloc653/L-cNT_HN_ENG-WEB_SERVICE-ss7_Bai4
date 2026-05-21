package com.example.bai4.controller;

import com.example.bai4.service.ProductService;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@AllArgsConstructor
public class ProductController {
    private ProductService productService;

    @GetMapping
    public String getProducts() {
        productService.getProducts();
        return "products";
    }
}
