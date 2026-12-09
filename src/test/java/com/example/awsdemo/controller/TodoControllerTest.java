package com.example.awsdemo.controller;

import com.example.awsdemo.dto.Todo;
import com.example.awsdemo.service.TodoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class TodoControllerTest {

    private MockMvc mockMvc;
    private TodoService todoService;

    @BeforeEach
    void setUp() {
        todoService = mock(TodoService.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new TodoController(todoService)).build();
    }

    @Test
    void supportsTodoLifecycle() throws Exception {
        String imageUrl = "https://example.com/presigned-image";
        Todo created = new Todo(1, "Practice Java", "Build a REST API", false, imageUrl);
        Todo updated = new Todo(1, "Practice Spring", "Build a REST API", true, imageUrl);
        when(todoService.create("Practice Java", "Build a REST API", imageUrl)).thenReturn(created);
        when(todoService.findAll()).thenReturn(List.of(created));
        when(todoService.update(1, "Practice Spring", "Build a REST API", true, imageUrl))
                .thenReturn(Optional.of(updated));
        when(todoService.findById(1)).thenReturn(Optional.of(updated));
        when(todoService.delete(1)).thenReturn(true);

        mockMvc.perform(post("/api/todos")
                        .contentType("application/json")
                        .content("{\"title\":\"Practice Java\",\"description\":\"Build a REST API\","
                                + "\"imageUrl\":\"" + imageUrl + "\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Practice Java"))
                .andExpect(jsonPath("$.completed").value(false))
                .andExpect(jsonPath("$.imageUrl").value(imageUrl));

        mockMvc.perform(get("/api/todos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Practice Java"));

        mockMvc.perform(put("/api/todos/1")
                        .contentType("application/json")
                        .content("{\"title\":\"Practice Spring\",\"description\":\"Build a REST API\","
                                + "\"completed\":true,\"imageUrl\":\"" + imageUrl + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Practice Spring"))
                .andExpect(jsonPath("$.completed").value(true))
                .andExpect(jsonPath("$.imageUrl").value(imageUrl));

        mockMvc.perform(get("/api/todos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Practice Spring"));

        mockMvc.perform(delete("/api/todos/1"))
                .andExpect(status().isNoContent());

        when(todoService.findById(1)).thenReturn(Optional.empty());
        mockMvc.perform(get("/api/todos/1"))
                .andExpect(status().isNotFound());
    }
}
