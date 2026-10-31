package com.example.awsdemo.controller;

import com.example.awsdemo.dto.HealthResponse;
import com.example.awsdemo.dto.HelloResponse;
import com.example.awsdemo.dto.InfoResponse;
import com.example.awsdemo.service.ApiService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class ApiController {

    private final ApiService apiService;

    public ApiController(ApiService apiService) {
        this.apiService = apiService;
    }

    @GetMapping("/hello")
    public HelloResponse hello() {
        return apiService.getHello();
    }

    @GetMapping("/health")
    public HealthResponse health() {
        return apiService.getHealth();
    }

    @GetMapping("/info")
    public InfoResponse info() {
        return apiService.getInfo();
    }
}
