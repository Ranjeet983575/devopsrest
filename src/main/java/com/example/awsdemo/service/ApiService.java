package com.example.awsdemo.service;

import com.example.awsdemo.dto.HealthResponse;
import com.example.awsdemo.dto.HelloResponse;
import com.example.awsdemo.dto.InfoResponse;
import org.springframework.stereotype.Service;

@Service
public class ApiService {

    private static final String APPLICATION_NAME = "aws-demo";

    public HelloResponse getHello() {
        return new HelloResponse(
                "Hello from Spring Boot running on AWS EC2!",
                APPLICATION_NAME,
                "SUCCESS");
    }

    public HealthResponse getHealth() {
        return new HealthResponse("UP", APPLICATION_NAME);
    }

    public InfoResponse getInfo() {
        return new InfoResponse(
                APPLICATION_NAME,
                "1.0.0",
                System.getProperty("java.specification.version"));
    }
}
