package com.example.awsdemo.service;

import com.example.awsdemo.dto.Todo;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TodoServiceTest {

    private final TodoService todoService = new TodoService();

    @Test
    void createsListsUpdatesAndDeletesTodosInMemory() {
        Todo created = todoService.create("Practice Java", "Build a REST API");

        assertEquals(1, created.id());
        assertFalse(created.completed());
        assertEquals("Practice Java", todoService.findAll().getFirst().title());
        assertEquals(created, todoService.findById(created.id()).orElseThrow());

        Todo updated = todoService.update(created.id(), "Practice Spring", null, true).orElseThrow();
        assertEquals("Practice Spring", updated.title());
        assertTrue(updated.completed());
        assertTrue(todoService.delete(created.id()));
        assertTrue(todoService.findAll().isEmpty());
        assertFalse(todoService.findById(created.id()).isPresent());
    }

    @Test
    void returnsEmptyForMissingTodoUpdatesAndDeletes() {
        assertTrue(todoService.findById(99).isEmpty());
        assertTrue(todoService.update(99, "Missing", null, false).isEmpty());
        assertFalse(todoService.delete(99));
    }
}
