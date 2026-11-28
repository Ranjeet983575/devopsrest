package com.example.awsdemo.service;

import com.example.awsdemo.dto.HealthResponse;
import com.example.awsdemo.dto.HelloResponse;
import com.example.awsdemo.dto.InfoResponse;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ApiServiceTest {

    private final ApiService apiService = new ApiService();

    @Test
    void returnsWelcomeDetails() {
        HelloResponse response = apiService.getHello();

        assertEquals("Hello from Spring Boot running on AWS EC2!", response.getMessage());
        assertEquals("aws-demo", response.getApplication());
        assertEquals("SUCCESS", response.getStatus());
    }

    @Test
    void returnsHealthDetails() {
        HealthResponse response = apiService.getHealth();

        assertEquals("UP", response.getStatus());
        assertEquals("aws-demo", response.getApplication());
    }

    @Test
    void returnsApplicationInformation() {
        InfoResponse response = apiService.getInfo();

        assertEquals("aws-demo", response.getApplication());
        assertEquals("1.0.0", response.getVersion());
        assertEquals(System.getProperty("java.specification.version"), response.getJavaVersion());
    }
}
