package com.example.awsdemo.controller;

import com.example.awsdemo.dto.HealthResponse;
import com.example.awsdemo.dto.HelloResponse;
import com.example.awsdemo.dto.InfoResponse;
import com.example.awsdemo.service.ApiService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ApiControllerTest {

    private ApiService apiService;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        apiService = mock(ApiService.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new ApiController(apiService)).build();
    }

    @Test
    void helloReturnsWelcomeJson() throws Exception {
        when(apiService.getHello()).thenReturn(
                new HelloResponse("Hello from Spring Boot running on AWS EC2!", "aws-demo", "SUCCESS"));

        mockMvc.perform(get("/api/hello"))
                .andExpect(status().isOk())
                .andExpect(content().json(
                        "{\"message\":\"Hello from Spring Boot running on AWS EC2!\",\"application\":\"aws-demo\",\"status\":\"SUCCESS\"}"));
    }

    @Test
    void healthReturnsHealthJson() throws Exception {
        when(apiService.getHealth()).thenReturn(new HealthResponse("UP", "aws-demo"));

        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(content().json("{\"status\":\"UP\",\"application\":\"aws-demo\"}"));
    }

    @Test
    void infoReturnsApplicationJson() throws Exception {
        String javaVersion = System.getProperty("java.specification.version");
        when(apiService.getInfo()).thenReturn(new InfoResponse("aws-demo", "1.0.0", javaVersion));

        mockMvc.perform(get("/api/info"))
                .andExpect(status().isOk())
                .andExpect(content().json(
                        "{\"application\":\"aws-demo\",\"version\":\"1.0.0\",\"javaVersion\":\""
                                + javaVersion + "\"}"));
    }
}
