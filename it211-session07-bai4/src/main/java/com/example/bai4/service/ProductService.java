package com.example.bai4.service;

import org.springframework.stereotype.Service;

@Service
public class ProductService {
    public void getProducts() {
        throw new RuntimeException("Đã xảy ra lỗi");
    }
}
