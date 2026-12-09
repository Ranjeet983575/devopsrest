package com.example.awsdemo.service;

import com.example.awsdemo.dto.Todo;
import com.example.awsdemo.entity.TodoEntity;
import com.example.awsdemo.repository.TodoRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class TodoServiceTest {

    private final TodoRepository todoRepository = mock(TodoRepository.class);
    private final TodoService todoService = new TodoService(todoRepository);

    @Test
    void createsTodoWithOptionalImageUrl() {
        String imageUrl = "https://example.com/presigned-image";
        TodoEntity entity = new TodoEntity(1L, "Practice Java", "Build a REST API", false, imageUrl);
        when(todoRepository.save(any(TodoEntity.class))).thenReturn(entity);

        Todo created = todoService.create("Practice Java", "Build a REST API", imageUrl);

        assertEquals(new Todo(1, "Practice Java", "Build a REST API", false, imageUrl), created);
        ArgumentCaptor<TodoEntity> entityCaptor = ArgumentCaptor.forClass(TodoEntity.class);
        verify(todoRepository).save(entityCaptor.capture());
        assertEquals("Practice Java", entityCaptor.getValue().getTitle());
        assertEquals(imageUrl, entityCaptor.getValue().getImageUrl());
    }

    @Test
    void listsTodosFromRepository() {
        TodoEntity entity = new TodoEntity(1L, "Practice Java", null, false, null);
        when(todoRepository.findAll(Sort.by(Sort.Direction.ASC, "id"))).thenReturn(List.of(entity));

        assertEquals(List.of(new Todo(1, "Practice Java", null, false, null)), todoService.findAll());
        verify(todoRepository).findAll(Sort.by(Sort.Direction.ASC, "id"));
    }

    @Test
    void delegatesTodoLookupUpdateAndDelete() {
        String imageUrl = "https://example.com/presigned-image";
        TodoEntity entity = new TodoEntity(1L, "Old title", "Old description", false, null);
        Todo updatedTodo = new Todo(1, "Practice Spring", null, true, imageUrl);
        when(todoRepository.findById(1L)).thenReturn(Optional.of(entity));
        when(todoRepository.save(any(TodoEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(todoRepository.existsById(1L)).thenReturn(true);

        assertEquals(Optional.of(new Todo(1, "Old title", "Old description", false, null)),
                todoService.findById(1));
        assertEquals(Optional.of(updatedTodo),
                todoService.update(1, "Practice Spring", null, true, imageUrl));
        assertTrue(todoService.delete(1));
        verify(todoRepository).deleteById(1L);
    }

    @Test
    void returnsEmptyForMissingTodoUpdatesAndDeletes() {
        when(todoRepository.findById(99L)).thenReturn(Optional.empty());
        when(todoRepository.existsById(99L)).thenReturn(false);

        assertTrue(todoService.findById(99).isEmpty());
        assertTrue(todoService.update(99, "Missing", null, false, null).isEmpty());
        assertFalse(todoService.delete(99));
    }
}
