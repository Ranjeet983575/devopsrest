package com.example.awsdemo.controller;

import com.example.awsdemo.service.TodoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class TodoControllerTest {

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new TodoController(new TodoService())).build();
    }

    @Test
    void supportsTodoLifecycle() throws Exception {
        mockMvc.perform(post("/api/todos")
                        .contentType("application/json")
                        .content("{\"title\":\"Practice Java\",\"description\":\"Build a REST API\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Practice Java"))
                .andExpect(jsonPath("$.completed").value(false));

        mockMvc.perform(get("/api/todos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Practice Java"));

        mockMvc.perform(put("/api/todos/1")
                        .contentType("application/json")
                        .content("{\"title\":\"Practice Spring\",\"description\":null,\"completed\":true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Practice Spring"))
                .andExpect(jsonPath("$.completed").value(true));

        mockMvc.perform(get("/api/todos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Practice Spring"));

        mockMvc.perform(delete("/api/todos/1"))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/todos/1"))
                .andExpect(status().isNotFound());
    }
}
